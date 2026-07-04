package br.com.mraphaelpy.civitas.integration.telegram;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Component
public class TelegramWebhookRegistrar {

    private final WebClient webClient;

    @Value("${telegram.token:}")
    private String botToken;

    @Value("${telegram.api-url:https://api.telegram.org}")
    private String apiUrl;

    @Value("${telegram.webhook-url:}")
    private String webhookUrl;

    @Value("${telegram.webhook-secret:civitas-telegram-secret}")
    private String webhookSecret;

    public TelegramWebhookRegistrar(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void registrar() {
        if (!StringUtils.hasText(botToken)) {
            log.warn("[Telegram] Token não configurado — webhook não registrado.");
            return;
        }
        if (!StringUtils.hasText(webhookUrl)) {
            log.warn("[Telegram] TELEGRAM_WEBHOOK_URL não configurada — webhook não registrado.");
            return;
        }

        String url = apiUrl + "/bot" + botToken + "/setWebhook";
        String fullWebhookUrl = webhookUrl + "/" + webhookSecret;

        try {
            String response = webClient.post()
                    .uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(Map.of(
                            "url", fullWebhookUrl,
                            "allowed_updates", new String[]{"message"}
                    ))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            log.info("[Telegram] Webhook registrado em {}: {}", fullWebhookUrl, response);
        } catch (Exception e) {
            log.error("[Telegram] Falha ao registrar webhook: {}", e.getMessage(), e);
        }
    }
}
