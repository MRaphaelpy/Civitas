package br.com.mraphaelpy.civitas.service;

import br.com.mraphaelpy.civitas.exception.RegraDeNegocioException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
public class ImagemUploadService {

    private static final List<String> TIPOS_PERMITIDOS = List.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );
    private static final long TAMANHO_MAXIMO_BYTES = 10 * 1024 * 1024; 

    public ImagemProcessada processar(MultipartFile arquivo) {
        validarArquivo(arquivo);

        try {
            byte[] bytes = arquivo.getBytes();
            String contentType = arquivo.getContentType();
            String nomeOriginal = StringUtils.hasText(arquivo.getOriginalFilename())
                    ? arquivo.getOriginalFilename()
                    : "imagem";

            return new ImagemProcessada(bytes, contentType, nomeOriginal);
        } catch (IOException e) {
            log.error("Erro ao processar imagem de upload: {}", e.getMessage(), e);
            throw new RegraDeNegocioException("Erro ao salvar imagem. Tente novamente.");
        }
    }

    private void validarArquivo(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraDeNegocioException("O arquivo de imagem está vazio.");
        }
        if (!TIPOS_PERMITIDOS.contains(arquivo.getContentType())) {
            throw new RegraDeNegocioException(
                    "Tipo de arquivo não permitido: " + arquivo.getContentType() +
                    ". Aceitos: JPEG, PNG, WEBP.");
        }
        if (arquivo.getSize() > TAMANHO_MAXIMO_BYTES) {
            throw new RegraDeNegocioException("A imagem excede o tamanho máximo de 10 MB.");
        }
    }

    public record ImagemProcessada(byte[] bytes, String contentType, String nomeOriginal) {
    }
}
