package br.com.mraphaelpy.civitas.integration.whatsapp;

import br.com.mraphaelpy.civitas.integration.whatsapp.dto.WhatsAppWebhookPayload;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;







@Slf4j
@RestController
@RequestMapping("/webhook/whatsapp")
@RequiredArgsConstructor
@Tag(name = "WhatsApp Webhook", description = "Endpoint de integração com a WhatsApp Business API")
public class WhatsAppWebhookController {

    private final WhatsAppService whatsAppService;

    @Value("${whatsapp.verify-token}")
    private String verifyToken;

    @GetMapping
    @Operation(
            summary = "Verificação do webhook (Meta)",
            description = "Endpoint de verificação chamado pela Meta para validar o webhook. " +
                          "Retorna o hub.challenge se o token for válido."
    )
    @ApiResponse(responseCode = "200", description = "Token válido, challenge retornado")
    @ApiResponse(responseCode = "403", description = "Token de verificação inválido")
    public ResponseEntity<String> verificarWebhook(
            @Parameter(description = "Modo de verificação (deve ser 'subscribe')")
            @RequestParam("hub.mode") String mode,

            @Parameter(description = "Token de verificação enviado pela Meta")
            @RequestParam("hub.verify_token") String token,

            @Parameter(description = "Challenge a ser retornado")
            @RequestParam("hub.challenge") String challenge) {

        log.info("Recebendo verificação de webhook WhatsApp. Mode: {}", mode);

        if ("subscribe".equals(mode) && verifyToken.equals(token)) {
            log.info("Webhook WhatsApp verificado com sucesso");
            return ResponseEntity.ok(challenge);
        }

        log.warn("Falha na verificação do webhook. Token inválido.");
        return ResponseEntity.status(403).body("Token de verificação inválido");
    }

    @PostMapping
    @Operation(
            summary = "Receber mensagem/evento do WhatsApp",
            description = "Endpoint principal do webhook. Recebe eventos da WhatsApp Business API, " +
                          "extrai mensagens, cria ocorrências e envia respostas automáticas."
    )
    @ApiResponse(responseCode = "200", description = "Evento processado com sucesso")
    public ResponseEntity<Void> receberMensagem(@RequestBody WhatsAppWebhookPayload payload) {
        log.info("Webhook WhatsApp recebido. Object: {}", payload.getObject());

        if (!"whatsapp_business_account".equals(payload.getObject())) {
            log.warn("Payload não é do tipo esperado: {}", payload.getObject());
            return ResponseEntity.ok().build();
        }

        new Thread(() -> {
            try {
                whatsAppService.processarWebhook(payload);
            } catch (Exception e) {
                log.error("Erro ao processar webhook WhatsApp: {}", e.getMessage(), e);
            }
        }).start();

        return ResponseEntity.ok().build();
    }
}
