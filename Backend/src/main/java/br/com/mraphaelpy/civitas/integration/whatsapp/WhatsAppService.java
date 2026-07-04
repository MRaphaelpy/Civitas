package br.com.mraphaelpy.civitas.integration.whatsapp;

import br.com.mraphaelpy.civitas.integration.bot.BotFluxoService;
import br.com.mraphaelpy.civitas.integration.bot.BotInput;
import br.com.mraphaelpy.civitas.integration.bot.BotResposta;
import br.com.mraphaelpy.civitas.integration.bot.Plataforma;
import br.com.mraphaelpy.civitas.integration.whatsapp.dto.WhatsAppWebhookPayload;
import br.com.mraphaelpy.civitas.service.ImagemUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppService {

    private final WhatsAppParser parser;
    private final WhatsAppMediaService mediaService;
    private final WhatsAppSender sender;
    private final BotFluxoService fluxoService;

    public void processarWebhook(WhatsAppWebhookPayload payload) {
        if (payload.getEntry() == null || payload.getEntry().isEmpty()) {
            log.warn("Payload do WhatsApp sem entries. Ignorando.");
            return;
        }

        payload.getEntry().forEach(entry -> {
            if (entry.getChanges() == null) return;
            entry.getChanges().forEach(change -> {
                if (change.getValue() == null) {
                    return;
                }

                if (change.getValue().getStatuses() != null) {
                    change.getValue().getStatuses().forEach(this::logarStatusEntrega);
                }

                if (change.getValue().getMessages() == null) {
                    return;
                }

                change.getValue().getMessages().forEach(message -> {
                    try {
                        processarMensagem(message);
                    } catch (Exception e) {
                        log.error("Erro ao processar mensagem WhatsApp do número {}: {}",
                                message.getFrom(), e.getMessage(), e);
                    }
                });
            });
        });
    }

    private void logarStatusEntrega(WhatsAppWebhookPayload.Status status) {
        if (status == null) {
            return;
        }

        if (status.getErrors() == null || status.getErrors().isEmpty()) {
            log.info("Status WhatsApp. messageId={} para={} status={}",
                    status.getId(), status.getRecipientId(), status.getStatus());
            return;
        }

        WhatsAppWebhookPayload.StatusError erro = status.getErrors().get(0);
        String detalhes = erro.getErrorData() != null ? erro.getErrorData().getDetails() : null;
        log.warn("Falha de entrega WhatsApp. messageId={} para={} status={} code={} title={} details={}",
                status.getId(), status.getRecipientId(), status.getStatus(), erro.getCode(), erro.getTitle(), detalhes);
    }

    private void processarMensagem(WhatsAppWebhookPayload.Message message) {
        String telefone = message.getFrom();
        String tipoMsg  = message.getType();
        log.info("Processando mensagem WhatsApp. De: {} | Tipo: {}", telefone, tipoMsg);

        ImagemUploadService.ImagemProcessada imagem = null;
        if ("image".equals(tipoMsg) && message.getImage() != null) {
            log.info("Imagem recebida via WhatsApp. Media ID: {}", message.getImage().getId());
            imagem = mediaService.baixarImagem(message.getImage().getId(), message.getImage().getMimeType());
        }

        BotInput input = BotInput.builder()
                .usuarioId(telefone)
                .texto(parser.extrairTexto(message))
                .latitude(parser.extrairLatitude(message))
                .longitude(parser.extrairLongitude(message))
                .enderecoAproximado(parser.extrairEndereco(message))
                .imagemUrl(null)
                .imagemDados(imagem != null ? imagem.bytes() : null)
                .imagemContentType(imagem != null ? imagem.contentType() : null)
                .plataforma(Plataforma.WHATSAPP)
                .build();

        BotResposta resposta = fluxoService.processar(input);
        if (StringUtils.hasText(resposta.getTexto())) {
            sender.enviar(telefone, resposta.getTexto());
        }
    }
}
