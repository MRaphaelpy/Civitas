package br.com.mraphaelpy.civitas.service;

import br.com.mraphaelpy.civitas.exception.RegraDeNegocioException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ImagemUploadService {

    private static final List<String> TIPOS_PERMITIDOS = List.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private static final long TAMANHO_MAXIMO_BYTES = 10 * 1024 * 1024; // 10MB

    public Optional<ImagemProcessada> processar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            return Optional.empty();
        }

        validarArquivo(arquivo);

        try {
            byte[] bytes = arquivo.getBytes();

            validarConteudoImagem(bytes);

            String contentType = normalizarContentType(arquivo.getContentType());

            String nomeOriginal = StringUtils.hasText(arquivo.getOriginalFilename())
                    ? StringUtils.cleanPath(arquivo.getOriginalFilename())
                    : "imagem";

            if (nomeOriginal.contains("..")) {
                throw new RegraDeNegocioException("Nome de arquivo inválido.");
            }

            return Optional.of(new ImagemProcessada(bytes, contentType, nomeOriginal));

        } catch (IOException e) {
            log.error("Erro ao processar imagem de upload: {}", e.getMessage(), e);
            throw new RegraDeNegocioException("Erro ao processar imagem. Tente novamente.");
        }
    }

    private void validarArquivo(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraDeNegocioException("O arquivo de imagem está vazio.");
        }

        String contentType = arquivo.getContentType();

        if (!StringUtils.hasText(contentType) || !TIPOS_PERMITIDOS.contains(contentType)) {
            throw new RegraDeNegocioException(
                    "Tipo de arquivo não permitido. Aceitos: JPEG, PNG, WEBP."
            );
        }

        if (arquivo.getSize() > TAMANHO_MAXIMO_BYTES) {
            throw new RegraDeNegocioException("A imagem excede o tamanho máximo de 10 MB.");
        }
    }

    private void validarConteudoImagem(byte[] bytes) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            if (image == null) {
                throw new RegraDeNegocioException("Arquivo não é uma imagem válida.");
            }
        } catch (IOException e) {
            throw new RegraDeNegocioException("Erro ao validar conteúdo da imagem.");
        }
    }

    private String normalizarContentType(String contentType) {
        if ("image/jpg".equalsIgnoreCase(contentType)) {
            return "image/jpeg";
        }
        return contentType;
    }

    public record ImagemProcessada(
            byte[] bytes,
            String contentType,
            String nomeOriginal
    ) {}
}