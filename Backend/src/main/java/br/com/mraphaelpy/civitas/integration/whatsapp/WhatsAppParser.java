package br.com.mraphaelpy.civitas.integration.whatsapp;

import br.com.mraphaelpy.civitas.integration.whatsapp.dto.WhatsAppWebhookPayload;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class WhatsAppParser {

    public String extrairTexto(WhatsAppWebhookPayload.Message message) {
        if (message.getText() != null && message.getText().getBody() != null) {
            return message.getText().getBody().trim();
        }
        if (message.getImage() != null && message.getImage().getCaption() != null) {
            return message.getImage().getCaption().trim();
        }
        return null;
    }

    public Double extrairLatitude(WhatsAppWebhookPayload.Message message) {
        return Optional.ofNullable(message.getLocation())
                .map(WhatsAppWebhookPayload.Location::getLatitude)
                .orElse(null);
    }

    public Double extrairLongitude(WhatsAppWebhookPayload.Message message) {
        return Optional.ofNullable(message.getLocation())
                .map(WhatsAppWebhookPayload.Location::getLongitude)
                .orElse(null);
    }

    public String extrairEndereco(WhatsAppWebhookPayload.Message message) {
        return Optional.ofNullable(message.getLocation())
                .map(WhatsAppWebhookPayload.Location::getAddress)
                .orElse(null);
    }
}
