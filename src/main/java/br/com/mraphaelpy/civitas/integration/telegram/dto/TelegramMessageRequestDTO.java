package br.com.mraphaelpy.civitas.integration.telegram.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TelegramMessageRequestDTO {
    @JsonProperty("chat_id")
    private Long chatId;
    
    private String text;

    @JsonProperty("parse_mode")
    private String parseMode;
}
