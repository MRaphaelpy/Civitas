package br.com.mraphaelpy.civitas.integration.telegram;

import br.com.mraphaelpy.civitas.dto.OcorrenciaRequestDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaResponseDTO;
import br.com.mraphaelpy.civitas.service.ImagemUploadService;
import br.com.mraphaelpy.civitas.service.OcorrenciaService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramService {

    private final OcorrenciaService ocorrenciaService;
    private final ImagemUploadService imagemUploadService;
    private final WebClient.Builder webClientBuilder;

    @Value("${telegram.token:}")
    private String telegramBotToken;

    @Value("${telegram.api-url:https://api.telegram.org}")
    private String apiUrl;

    @Value("${telegram.enabled:false}")
    private boolean telegramEnabled;

    public void processarWebhook(JsonNode payload) {
        JsonNode message = extrairMensagem(payload);
        if (message == null) {
            log.debug("Update Telegram sem mensagem processável. Ignorando.");
            return;
        }

        long chatId = message.path("chat").path("id").asLong(0L);
        if (chatId == 0L) {
            log.warn("Update Telegram sem chat.id válido. Ignorando.");
            return;
        }

        String texto = extrairTexto(message);
        Double latitude = extrairLatitude(message);
        Double longitude = extrairLongitude(message);

        String imagemUrl = null;
        String photoFileId = extrairMaiorPhotoFileId(message);
        if (photoFileId != null) {
            log.info("Imagem recebida via Telegram. file_id={}", photoFileId);
            imagemUrl = baixarESalvarImagem(photoFileId);
        }

        if (texto == null && imagemUrl == null) {
            enviarResposta(chatId, "Oi! Me mande um relato em texto ou uma foto para registrar sua ocorrência.");
            return;
        }

        if (texto == null) {
            enviarResposta(chatId, "Foto recebida! Agora me diga o que aconteceu.");
            return;
        }

        OcorrenciaRequestDTO dto = OcorrenciaRequestDTO.builder()
                .descricao(texto)
                .latitude(latitude)
                .longitude(longitude)
                .imagemUrl(imagemUrl)
                .telefoneUsuario(mapearTelefoneTelegram(chatId))
                .enderecoAproximado(null)
                .build();

        OcorrenciaResponseDTO ocorrencia = ocorrenciaService.criar(dto);
        log.info("Ocorrência #{} criada via Telegram no chat {}", ocorrencia.getId(), chatId);

        enviarResposta(chatId, "Recebido! Protocolo #" + ocorrencia.getId());
    }

    public void enviarResposta(long chatId, String texto) {
        if (!integracaoAtiva()) {
            log.info("[MOCK] Resposta Telegram -> {} : {}", chatId, texto);
            return;
        }

        String url = apiUrl + "/bot" + telegramBotToken + "/sendMessage";
        Map<String, Object> request = Map.of(
                "chat_id", chatId,
                "text", texto
        );

        try {
            webClientBuilder.build()
                    .post()
                    .uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            log.info("Mensagem enviada no Telegram para chat {}", chatId);
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem Telegram para chat {}: {}", chatId, e.getMessage(), e);
        }
    }

    private String baixarESalvarImagem(String fileId) {
        if (!integracaoAtiva()) {
            log.info("[MOCK] Download de imagem Telegram ignorado. file_id={}", fileId);
            return "http://localhost:8081/imagens/mock-telegram-" + fileId + ".jpg";
        }

        try {
            String getFileUrl = apiUrl + "/bot" + telegramBotToken + "/getFile?file_id="
                    + URLEncoder.encode(fileId, StandardCharsets.UTF_8);

            JsonNode fileNode = webClientBuilder.build()
                    .get()
                    .uri(getFileUrl)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            String filePath = fileNode != null
                    ? fileNode.path("result").path("file_path").asText(null)
                    : null;

            if (!StringUtils.hasText(filePath)) {
                log.error("Telegram getFile não retornou file_path para file_id={}", fileId);
                return null;
            }

            String downloadUrl = apiUrl + "/file/bot" + telegramBotToken + "/" + filePath;

            byte[] bytes = webClientBuilder.build()
                    .get()
                    .uri(downloadUrl)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block();

            if (bytes == null || bytes.length == 0) {
                log.error("Imagem do Telegram vazia para file_id={}", fileId);
                return null;
            }

            String extensao = resolverExtensao(filePath);
            return imagemUploadService.salvarBytes(bytes, extensao);

        } catch (Exception e) {
            log.error("Erro ao baixar imagem do Telegram (file_id={}): {}", fileId, e.getMessage(), e);
            return null;
        }
    }

    private JsonNode extrairMensagem(JsonNode payload) {
        if (payload == null) {
            return null;
        }

        JsonNode message = payload.get("message");
        if (message != null && !message.isNull()) {
            return message;
        }

        JsonNode editedMessage = payload.get("edited_message");
        if (editedMessage != null && !editedMessage.isNull()) {
            return editedMessage;
        }

        return null;
    }

    private String extrairTexto(JsonNode message) {
        String text = message.path("text").asText(null);
        if (StringUtils.hasText(text)) {
            return text.trim();
        }

        String caption = message.path("caption").asText(null);
        if (StringUtils.hasText(caption)) {
            return caption.trim();
        }

        return null;
    }

    private Double extrairLatitude(JsonNode message) {
        JsonNode location = message.get("location");
        if (location == null || location.isNull() || !location.has("latitude")) {
            return null;
        }
        return location.get("latitude").asDouble();
    }

    private Double extrairLongitude(JsonNode message) {
        JsonNode location = message.get("location");
        if (location == null || location.isNull() || !location.has("longitude")) {
            return null;
        }
        return location.get("longitude").asDouble();
    }

    private String extrairMaiorPhotoFileId(JsonNode message) {
        JsonNode photos = message.get("photo");
        if (photos == null || !photos.isArray() || photos.isEmpty()) {
            return null;
        }

        JsonNode maior = photos.get(photos.size() - 1);
        String fileId = maior.path("file_id").asText(null);
        return StringUtils.hasText(fileId) ? fileId : null;
    }

    private String resolverExtensao(String filePath) {
        if (!StringUtils.hasText(filePath) || !filePath.contains(".")) {
            return "jpg";
        }

        String ext = filePath.substring(filePath.lastIndexOf('.') + 1).toLowerCase();
        return switch (ext) {
            case "png", "webp", "gif", "jpg", "jpeg" -> ext.equals("jpeg") ? "jpg" : ext;
            default -> "jpg";
        };
    }

    private String mapearTelefoneTelegram(long chatId) {
        String digits = String.valueOf(chatId).replace("-", "");
        if (!StringUtils.hasText(digits)) {
            return "99999999";
        }

        if (digits.length() < 8) {
            digits = "9".repeat(8 - digits.length()) + digits;
        }

        if (digits.length() > 15) {
            digits = digits.substring(0, 15);
        }

        if (digits.charAt(0) == '0') {
            digits = "9" + digits.substring(1);
        }

        return digits;
    }

    private boolean integracaoAtiva() {
        if (!telegramEnabled) {
            return false;
        }

        if (!StringUtils.hasText(telegramBotToken)) {
            log.warn("telegram.enabled=true, mas telegram.token não foi configurado. Entrando em modo mock.");
            return false;
        }

        return true;
    }
}
