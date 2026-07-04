package br.com.mraphaelpy.civitas.integration.telegram;

import br.com.mraphaelpy.civitas.integration.telegram.dto.TelegramMessageDTO;
import br.com.mraphaelpy.civitas.integration.telegram.dto.TelegramUpdateDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
public class TelegramParser {

    public TelegramMessageDTO extrairMensagem(TelegramUpdateDTO payload) {
        if (payload == null) return null;
        if (payload.getMessage() != null) return payload.getMessage();
        if (payload.getEditedMessage() != null) return payload.getEditedMessage();
        return null;
    }

    public long extrairChatId(TelegramMessageDTO message) {
        return message != null && message.getChat() != null && message.getChat().getId() != null 
                ? message.getChat().getId() 
                : 0L;
    }

    public String extrairTexto(TelegramMessageDTO message) {
        if (message == null) return null;
        if (StringUtils.hasText(message.getText())) return message.getText().trim();
        if (StringUtils.hasText(message.getCaption())) return message.getCaption().trim();
        return null;
    }

    public Double extrairLatitude(TelegramMessageDTO message) {
        return message != null && message.getLocation() != null ? message.getLocation().getLatitude() : null;
    }

    public Double extrairLongitude(TelegramMessageDTO message) {
        return message != null && message.getLocation() != null ? message.getLocation().getLongitude() : null;
    }

    public String extrairMaiorPhotoFileId(TelegramMessageDTO message) {
        if (message == null || message.getPhoto() == null || message.getPhoto().isEmpty()) return null;
        return message.getPhoto().get(message.getPhoto().size() - 1).getFileId();
    }
}
