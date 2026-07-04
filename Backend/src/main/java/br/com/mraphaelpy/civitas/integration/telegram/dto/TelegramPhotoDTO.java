package br.com.mraphaelpy.civitas.integration.telegram.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class TelegramPhotoDTO {
    @JsonProperty("file_id")
    private String fileId;
    
    @JsonProperty("file_unique_id")
    private String fileUniqueId;
    
    private Integer width;
    private Integer height;
    
    @JsonProperty("file_size")
    private Integer fileSize;
}
