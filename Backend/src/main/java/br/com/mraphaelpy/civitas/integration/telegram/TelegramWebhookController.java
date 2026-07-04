package br.com.mraphaelpy.civitas.integration.telegram;

import br.com.mraphaelpy.civitas.integration.telegram.dto.TelegramUpdateDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook/telegram")
@RequiredArgsConstructor
public class TelegramWebhookController {

    private final TelegramService telegramService;

    @PostMapping("/{secret}")
    public ResponseEntity<Void> receberUpdate(@PathVariable String secret,
                                              @RequestBody TelegramUpdateDTO payload) {
        new Thread(() -> telegramService.processarWebhook(payload)).start();
        return ResponseEntity.ok().build();
    }
}
