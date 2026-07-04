package br.com.mraphaelpy.civitas.integration.telegram;

import br.com.mraphaelpy.civitas.integration.bot.BotFluxoService;
import br.com.mraphaelpy.civitas.integration.bot.BotInput;
import br.com.mraphaelpy.civitas.integration.bot.BotResposta;
import br.com.mraphaelpy.civitas.integration.bot.Plataforma;
import br.com.mraphaelpy.civitas.integration.telegram.dto.TelegramMessageDTO;
import br.com.mraphaelpy.civitas.integration.telegram.dto.TelegramUpdateDTO;
import br.com.mraphaelpy.civitas.service.ImagemUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramService {

    private final TelegramParser parser;
    private final TelegramMediaService mediaService;
    private final TelegramSender sender;
    private final BotFluxoService fluxoService;

    public void processarWebhook(TelegramUpdateDTO payload) {
        TelegramMessageDTO message = parser.extrairMensagem(payload);
        if (message == null) {
            log.debug("Update Telegram sem mensagem processável. Ignorando.");
            return;
        }

        long chatId = parser.extrairChatId(message);
        if (chatId == 0L) {
            log.warn("Update Telegram sem chat.id válido. Ignorando.");
            return;
        }

        String photoFileId = parser.extrairMaiorPhotoFileId(message);
        ImagemUploadService.ImagemProcessada imagem = null;
        if (StringUtils.hasText(photoFileId)) {
            log.info("Imagem recebida via Telegram. file_id={}", photoFileId);
            imagem = mediaService.baixarImagem(photoFileId);
        }

        BotInput input = BotInput.builder()
                .usuarioId(mapearParaTelefone(chatId))
                .texto(parser.extrairTexto(message))
                .latitude(parser.extrairLatitude(message))
                .longitude(parser.extrairLongitude(message))
                .imagemUrl(null)
                .imagemDados(imagem != null ? imagem.bytes() : null)
                .imagemContentType(imagem != null ? imagem.contentType() : null)
                .plataforma(Plataforma.TELEGRAM)
                .build();

        BotResposta resposta = fluxoService.processar(input);

        switch (resposta.getAcaoTeclado()) {
            case MOSTRAR_BOTAO_LOCALIZACAO -> sender.enviarComBotaoLocalizacao(chatId, resposta.getTexto());
            case REMOVER_TECLADO          -> sender.enviarRemoveTeclado(chatId, resposta.getTexto());
            default                        -> sender.enviar(chatId, resposta.getTexto());
        }
    }

    private String mapearParaTelefone(long chatId) {
        String digits = String.valueOf(chatId).replace("-", "");
        if (digits.length() < 8) digits = "9".repeat(8 - digits.length()) + digits;
        if (digits.length() > 15) digits = digits.substring(0, 15);
        if (digits.charAt(0) == '0') digits = "9" + digits.substring(1);
        return digits;
    }
}
