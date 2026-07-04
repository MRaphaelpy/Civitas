package br.com.mraphaelpy.civitas.integration.telegram;

import br.com.mraphaelpy.civitas.integration.telegram.dto.TelegramKeyboardButtonDTO;
import br.com.mraphaelpy.civitas.integration.telegram.dto.TelegramMessageRequestDTO;
import br.com.mraphaelpy.civitas.integration.telegram.dto.TelegramReplyKeyboardMarkupDTO;
import br.com.mraphaelpy.civitas.integration.telegram.dto.TelegramReplyKeyboardRemoveDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramSender {

    private final WebClient.Builder webClientBuilder;

    @Value("${telegram.token:}")
    private String botToken;

    @Value("${telegram.api-url:https://api.telegram.org}")
    private String apiUrl;

    public void enviar(long chatId, String texto) {
        enviarComMarkup(chatId, texto, null);
    }

    public void enviarComBotaoLocalizacao(long chatId, String texto) {
        if (!integracaoAtiva()) {
            log.info("[MOCK] Telegram (botão localização) → {} : {}", chatId, texto);
            return;
        }
        TelegramReplyKeyboardMarkupDTO teclado = TelegramReplyKeyboardMarkupDTO.builder()
                .keyboard(List.of(List.of(
                        TelegramKeyboardButtonDTO.builder()
                                .text("📍 Enviar minha localização")
                                .requestLocation(true)
                                .build()
                )))
                .resizeKeyboard(true)
                .oneTimeKeyboard(true)
                .build();
        enviarComMarkup(chatId, texto, teclado);
    }

    public void enviarRemoveTeclado(long chatId, String texto) {
        if (!integracaoAtiva()) {
            log.info("[MOCK] Telegram (remove teclado) → {} : {}", chatId, texto);
            return;
        }
        TelegramReplyKeyboardRemoveDTO remove = TelegramReplyKeyboardRemoveDTO.builder()
                .removeKeyboard(true)
                .build();
        enviarComMarkup(chatId, texto, remove);
    }

    private void enviarComMarkup(long chatId, String texto, Object markup) {
        if (!integracaoAtiva()) {
            log.info("[MOCK] Telegram → {} : {}", chatId, texto);
            return;
        }

        String url = apiUrl + "/bot" + botToken + "/sendMessage";
        TelegramMessageRequestDTO requestDTO = TelegramMessageRequestDTO.builder()
                .chatId(chatId)
                .text(texto)
                .parseMode("HTML")
                .replyMarkup(markup)
                .build();

        try {
            webClientBuilder.build()
                    .post()
                    .uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(requestDTO)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            log.info("Mensagem enviada no Telegram para chat {}", chatId);
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem Telegram para chat {}: {}", chatId, e.getMessage(), e);
        }
    }

    public boolean integracaoAtiva() {
        if (!StringUtils.hasText(botToken)) {
            log.warn("telegram.token não configurado. Modo mock ativado.");
            return false;
        }
        return true;
    }
}
