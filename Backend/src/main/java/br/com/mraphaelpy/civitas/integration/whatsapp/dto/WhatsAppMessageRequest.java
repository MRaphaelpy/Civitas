package br.com.mraphaelpy.civitas.integration.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class WhatsAppMessageRequest {

    @JsonProperty("messaging_product")
    @Builder.Default
    private String messagingProduct = "whatsapp";

    @JsonProperty("recipient_type")
    @Builder.Default
    private String recipientType = "individual";

    @JsonProperty("to")
    private String to;

    @JsonProperty("type")
    @Builder.Default
    private String type = "text";

    @JsonProperty("text")
    private TextBody text;

    @Data
    @Builder
    public static class TextBody {
        @JsonProperty("preview_url")
        @Builder.Default
        private boolean previewUrl = false;

        @JsonProperty("body")
        private String body;
    }

    public static WhatsAppMessageRequest textMessage(String to, String body) {
        return WhatsAppMessageRequest.builder()
                .to(to)
                .text(TextBody.builder().body(body).build())
                .build();
    }
}
