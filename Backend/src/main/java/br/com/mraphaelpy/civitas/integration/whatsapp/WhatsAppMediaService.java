package br.com.mraphaelpy.civitas.integration.whatsapp;

import br.com.mraphaelpy.civitas.service.ImagemUploadService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppMediaService {

    private final WebClient.Builder webClientBuilder;
    private final ImagemUploadService imagemUploadService;

    @Value("${whatsapp.token:}")
    private String token;

    @Value("${whatsapp.api-url:https://graph.facebook.com/v25.0}")
    private String apiUrl;

    @Value("${whatsapp.enabled:false}")
    private boolean enabled;

    public ImagemUploadService.ImagemProcessada baixarImagem(String mediaId, String mimeType) {
        if (!enabled) {
            log.info("[MOCK] Download de imagem WhatsApp ignorado. Media ID: {}", mediaId);
            return null;
        }

        try {
            String downloadUrl = obterUrlDeDownload(mediaId);
            if (downloadUrl == null) return null;

            byte[] bytes = baixarBytes(downloadUrl);
            if (bytes == null || bytes.length == 0) {
                log.error("Imagem baixada vazia para media ID: {}", mediaId);
                return null;
            }

            String extensao = resolverExtensao(mimeType);
            String contentType = resolverContentType(extensao);
            log.info("Imagem WhatsApp baixada ({} bytes)", bytes.length);
            return new ImagemUploadService.ImagemProcessada(bytes, contentType, "whatsapp-" + mediaId + "." + extensao);

        } catch (Exception e) {
            log.error("Erro ao baixar imagem do WhatsApp (media ID: {}): {}", mediaId, e.getMessage(), e);
            return null;
        }
    }

    private String obterUrlDeDownload(String mediaId) {
        JsonNode metaNode = webClientBuilder.build()
                .get()
                .uri(apiUrl + "/" + mediaId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (metaNode == null || !metaNode.has("url")) {
            log.error("Não foi possível obter URL de download para media ID: {}", mediaId);
            return null;
        }
        return metaNode.get("url").asText();
    }

    private byte[] baixarBytes(String downloadUrl) {
        return webClientBuilder.build()
                .get()
                .uri(downloadUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToMono(byte[].class)
                .block();
    }

    private String resolverExtensao(String mimeType) {
        if (mimeType == null) return "jpg";
        return switch (mimeType.toLowerCase()) {
            case "image/png"  -> "png";
            case "image/webp" -> "webp";
            default           -> "jpg";
        };
    }

    private String resolverContentType(String extensao) {
        return switch (extensao) {
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            default -> "image/jpeg";
        };
    }
}
