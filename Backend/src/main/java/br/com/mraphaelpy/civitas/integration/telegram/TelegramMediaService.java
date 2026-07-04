package br.com.mraphaelpy.civitas.integration.telegram;

import br.com.mraphaelpy.civitas.service.ImagemUploadService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramMediaService {

    private final WebClient.Builder webClientBuilder;
    private final ImagemUploadService imagemUploadService;

    @Value("${telegram.token:}")
    private String botToken;

    @Value("${telegram.api-url:https://api.telegram.org}")
    private String apiUrl;

    public ImagemUploadService.ImagemProcessada baixarImagem(String fileId) {
        if (!StringUtils.hasText(botToken)) {
            log.info("[MOCK] Download de imagem Telegram ignorado. file_id={}", fileId);
            return null;
        }

        try {
            String filePath = obterCaminhoDoArquivo(fileId);
            if (filePath == null) {
                return null;
            }

            byte[] bytes = baixarBytes(filePath);
            if (bytes == null || bytes.length == 0) {
                log.error("Imagem vazia para file_id={}", fileId);
                return null;
            }

            String extensao = resolverExtensao(filePath);
            String contentType = resolverContentType(extensao);
            return new ImagemUploadService.ImagemProcessada(bytes, contentType, "telegram-" + fileId + "." + extensao);

        } catch (Exception e) {
            log.error("Erro ao baixar imagem do Telegram (file_id={}): {}", fileId, e.getMessage(), e);
            return null;
        }
    }

    private String obterCaminhoDoArquivo(String fileId) throws Exception {
        String getFileUrl = apiUrl + "/bot" + botToken + "/getFile?file_id="
                + URLEncoder.encode(fileId, StandardCharsets.UTF_8);

        JsonNode response = webClientBuilder.build()
                .get()
                .uri(getFileUrl)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        String filePath = response != null
                ? response.path("result").path("file_path").asText(null)
                : null;

        if (!StringUtils.hasText(filePath)) {
            log.error("Telegram getFile não retornou file_path para file_id={}", fileId);
            return null;
        }
        return filePath;
    }

    private byte[] baixarBytes(String filePath) {
        String downloadUrl = apiUrl + "/file/bot" + botToken + "/" + filePath;
        return webClientBuilder.build()
                .get()
                .uri(downloadUrl)
                .retrieve()
                .bodyToMono(byte[].class)
                .block();
    }

    private String resolverExtensao(String filePath) {
        if (!StringUtils.hasText(filePath) || !filePath.contains(".")) return "jpg";
        String ext = filePath.substring(filePath.lastIndexOf('.') + 1).toLowerCase();
        return switch (ext) {
            case "png", "webp" -> ext;
            case "jpeg" -> "jpg";
            default -> "jpg";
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
