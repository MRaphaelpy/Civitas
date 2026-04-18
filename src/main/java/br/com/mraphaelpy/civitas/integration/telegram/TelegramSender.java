package br.com.mraphaelpy.civitas.integration.telegram;

import br.com.mraphaelpy.civitas.integration.telegram.dto.TelegramMessageRequestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramSender {

    private final WebClient.Builder webClientBuilder;

    @Value("${telegram.token:}")
    private String botToken;

    @Value("${telegram.api-url:https://api.telegram.org}")
    private String apiUrl;

    @Value("${telegram.enabled:false}")
    private boolean enabled;

    public void enviar(long chatId, String texto) {
        if (!integracaoAtiva()) {
            log.info("[MOCK] Telegram → {} : {}", chatId, texto);
            return;
        }

        String url = apiUrl + "/bot" + botToken + "/sendMessage";
        TelegramMessageRequestDTO requestDTO = TelegramMessageRequestDTO.builder()
                .chatId(chatId)
                .text(texto)
                .parseMode("HTML")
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
        if (!enabled) return false;
        if (!StringUtils.hasText(botToken)) {
            log.warn("telegram.enabled=true, mas telegram.token não configurado. Modo mock ativado.");
            return false;
        }
        return true;
    }
}
