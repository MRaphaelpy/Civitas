package br.com.mraphaelpy.civitas.integration.telegram;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/webhook/telegram")
@RequiredArgsConstructor
@Tag(name = "Telegram Webhook", description = "Endpoint de integração com Telegram Bot API")
public class TelegramWebhookController {

    private final TelegramService telegramService;

    @Value("${telegram.webhook-secret}")
    private String webhookSecret;

    @PostMapping("/{secret}")
    @Operation(
            summary = "Receber update do Telegram",
            description = "Endpoint principal para updates do Telegram Bot API"
    )
    @ApiResponse(responseCode = "200", description = "Update recebido")
    @ApiResponse(responseCode = "403", description = "Segredo inválido")
    public ResponseEntity<Void> receberUpdate(@PathVariable String secret,
                                              @RequestBody JsonNode payload) {
        if (!webhookSecret.equals(secret)) {
            log.warn("Webhook Telegram recusado por segredo inválido");
            return ResponseEntity.status(403).build();
        }

        new Thread(() -> {
            try {
                telegramService.processarWebhook(payload);
            } catch (Exception e) {
                log.error("Erro ao processar webhook Telegram: {}", e.getMessage(), e);
            }
        }).start();

        return ResponseEntity.ok().build();
    }
}
