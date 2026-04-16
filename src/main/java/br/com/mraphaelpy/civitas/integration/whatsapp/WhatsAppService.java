package br.com.mraphaelpy.civitas.integration.whatsapp;

import br.com.mraphaelpy.civitas.dto.OcorrenciaRequestDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaResponseDTO;
import br.com.mraphaelpy.civitas.integration.whatsapp.dto.WhatsAppMessageRequest;
import br.com.mraphaelpy.civitas.integration.whatsapp.dto.WhatsAppWebhookPayload;
import br.com.mraphaelpy.civitas.service.ImagemUploadService;
import br.com.mraphaelpy.civitas.service.OcorrenciaService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppService {

    private final OcorrenciaService ocorrenciaService;
    private final ImagemUploadService imagemUploadService;
    private final WebClient.Builder webClientBuilder;

    @Value("${whatsapp.token}")
    private String whatsappToken;

    @Value("${whatsapp.phone-id}")
    private String phoneId;

    @Value("${whatsapp.api-url}")
    private String apiUrl;

    @Value("${whatsapp.enabled:false}")
    private boolean whatsappEnabled;

    public void processarWebhook(WhatsAppWebhookPayload payload) {
        if (payload.getEntry() == null || payload.getEntry().isEmpty()) {
            log.warn("Payload do WhatsApp sem entries. Ignorando.");
            return;
        }

        payload.getEntry().forEach(entry -> {
            if (entry.getChanges() == null) return;
            entry.getChanges().forEach(change -> {
                if (change.getValue() == null || change.getValue().getMessages() == null) return;
                change.getValue().getMessages().forEach(message -> {
                    try {
                        processarMensagem(message, change.getValue());
                    } catch (Exception e) {
                        log.error("Erro ao processar mensagem WhatsApp do número {}: {}",
                                message.getFrom(), e.getMessage(), e);
                    }
                });
            });
        });
    }

    private void processarMensagem(WhatsAppWebhookPayload.Message message,
                                   WhatsAppWebhookPayload.Value value) {
        String telefone = message.getFrom();
        String tipo     = message.getType(); 
        log.info("Processando mensagem WhatsApp. De: {} | Tipo: {}", telefone, tipo);

        String texto    = extrairTexto(message);
        Double latitude = extrairLatitude(message);
        Double longitude= extrairLongitude(message);
        String endereco = extrairEndereco(message);

        String imagemUrl = null;
        if ("image".equals(tipo) && message.getImage() != null) {
            String mediaId = message.getImage().getId();
            log.info("Imagem recebida via WhatsApp. Media ID: {}", mediaId);
            imagemUrl = baixarESalvarImagem(mediaId, message.getImage().getMimeType());
        }

        if (texto == null && imagemUrl == null) {
            enviarResposta(telefone, "Oi! Como posso te ajudar hoje? Me mande uma foto ou mensagem com o seu relato.");
            return;
        }

        
        if (texto == null) {
            
            
            enviarResposta(telefone, "Foto recebida! O que aconteceu aqui?");
            return;
        }

        OcorrenciaRequestDTO dto = OcorrenciaRequestDTO.builder()
                .descricao(texto)
                .latitude(latitude)
                .longitude(longitude)
                .imagemUrl(imagemUrl)
                .telefoneUsuario(telefone)
                .enderecoAproximado(endereco)
                .build();

        OcorrenciaResponseDTO ocorrencia = ocorrenciaService.criar(dto);
        log.info("Ocorrência #{} criada via WhatsApp de {} | imagemUrl: {}",
                ocorrencia.getId(), telefone, imagemUrl);

        enviarResposta(telefone, "Recebido!");
    }

    private String baixarESalvarImagem(String mediaId, String mimeType) {
        if (!whatsappEnabled) {
            
            log.info("[MOCK] Download de imagem ignorado (whatsapp.enabled=false). Media ID: {}", mediaId);
            return "http://localhost:8080/imagens/mock-" + mediaId + ".jpg";
        }

        try {
            
            String metaUrl = apiUrl + "/" + mediaId;
            JsonNode metaNode = webClientBuilder.build()
                    .get()
                    .uri(metaUrl)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + whatsappToken)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (metaNode == null || !metaNode.has("url")) {
                log.error("Não foi possível obter a URL de download para o media ID: {}", mediaId);
                return null;
            }

            String downloadUrl = metaNode.get("url").asText();
            log.debug("URL de download da imagem WhatsApp: {}", downloadUrl);

            byte[] bytes = webClientBuilder.build()
                    .get()
                    .uri(downloadUrl)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + whatsappToken)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block();

            if (bytes == null || bytes.length == 0) {
                log.error("Imagem baixada está vazia para media ID: {}", mediaId);
                return null;
            }

            String extensao = resolverExtensao(mimeType);
            String url = imagemUploadService.salvarBytes(bytes, extensao);
            log.info("Imagem WhatsApp salva ({} bytes): {}", bytes.length, url);
            return url;

        } catch (Exception e) {
            log.error("Erro ao baixar imagem do WhatsApp (media ID: {}): {}", mediaId, e.getMessage(), e);
            return null;
        }
    }

    public void enviarResposta(String destinatario, String texto) {
        if (!whatsappEnabled) {
            log.info("[MOCK] Resposta WhatsApp → {} : {}", destinatario, texto);
            return;
        }

        WhatsAppMessageRequest request = WhatsAppMessageRequest.textMessage(destinatario, texto);
        String url = String.format("%s/%s/messages", apiUrl, phoneId);

        webClientBuilder.build()
                .post()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + whatsappToken)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(Mono.just(request), WhatsAppMessageRequest.class)
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(resp -> log.info("Resposta enviada ao {}", destinatario))
                .doOnError(org.springframework.web.reactive.function.client.WebClientResponseException.class, err -> {
                    log.error("Meta API recusou a mensagem para {}. Motivo: {}", destinatario, err.getResponseBodyAsString());
                })
                .doOnError(err -> log.error("Erro interno ao enviar resposta {}: {}", destinatario, err.getMessage()))
                .subscribe();
    }

    private String extrairTexto(WhatsAppWebhookPayload.Message message) {
        
        if (message.getText() != null && message.getText().getBody() != null) {
            return message.getText().getBody().trim();
        }
        
        if (message.getImage() != null && message.getImage().getCaption() != null) {
            return message.getImage().getCaption().trim();
        }
        return null;
    }

    private Double extrairLatitude(WhatsAppWebhookPayload.Message message) {
        return Optional.ofNullable(message.getLocation())
                .map(WhatsAppWebhookPayload.Location::getLatitude)
                .orElse(null);
    }

    private Double extrairLongitude(WhatsAppWebhookPayload.Message message) {
        return Optional.ofNullable(message.getLocation())
                .map(WhatsAppWebhookPayload.Location::getLongitude)
                .orElse(null);
    }

    private String extrairEndereco(WhatsAppWebhookPayload.Message message) {
        return Optional.ofNullable(message.getLocation())
                .map(WhatsAppWebhookPayload.Location::getAddress)
                .orElse(null);
    }

    private String resolverExtensao(String mimeType) {
        if (mimeType == null) return "jpg";
        return switch (mimeType.toLowerCase()) {
            case "image/png"  -> "png";
            case "image/webp" -> "webp";
            case "image/gif"  -> "gif";
            default           -> "jpg";
        };
    }

    private String construirMensagemConfirmacao(OcorrenciaResponseDTO ocorrencia, boolean temFoto) {
        return String.format("""
                ✅ *Ocorrência registrada com sucesso!*
                
                📋 *Protocolo:* #%d
                🏷️ *Tipo:* %s
                📌 *Status:* %s
                📸 *Foto:* %s
                📅 *Data:* %s
                
                Obrigado por contribuir com nossa cidade! 🌳
                Acompanhe seu protocolo pelo app Civitas.
                """,
                ocorrencia.getId(),
                formatarTipo(ocorrencia.getTipo().name()),
                ocorrencia.getStatus().name(),
                temFoto ? "Recebida e salva ✔" : "Não enviada",
                ocorrencia.getDataCriacao().toString().replace("T", " ").substring(0, 16)
        );
    }

    private String formatarTipo(String tipo) {
        return switch (tipo) {
            case "BURACO"     -> "Buraco / Pavimento";
            case "LIXO"       -> "Descarte de Lixo";
            case "VAZAMENTO"  -> "Vazamento de Água";
            case "ILUMINACAO" -> "Iluminação Pública";
            case "ALAGAMENTO" -> "Alagamento";
            case "ANIMAL"     -> "Animal em Situação de Risco";
            default           -> tipo;
        };
    }
}
