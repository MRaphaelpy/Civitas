package br.com.mraphaelpy.civitas.integration.telegram.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class TelegramMessageDTO {
    @JsonProperty("message_id")
    private Long messageId;

    private TelegramChatDTO chat;

    private String text;

    private String caption;

    private TelegramLocationDTO location;

    private List<TelegramPhotoDTO> photo;
}
