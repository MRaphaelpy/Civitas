package br.com.mraphaelpy.civitas.integration.whatsapp;

import br.com.mraphaelpy.civitas.integration.whatsapp.dto.WhatsAppWebhookPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook/whatsapp")
@RequiredArgsConstructor
public class WhatsAppWebhookController {

    private final WhatsAppService whatsAppService;

    @GetMapping
    public ResponseEntity<String> verificarWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {
        
        return ResponseEntity.ok(challenge);
    }

    @PostMapping
    public ResponseEntity<Void> receberMensagem(@RequestBody WhatsAppWebhookPayload payload) {
        new Thread(() -> whatsAppService.processarWebhook(payload)).start();
        return ResponseEntity.ok().build();
    }
}
