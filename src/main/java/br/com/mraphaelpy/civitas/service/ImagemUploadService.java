package br.com.mraphaelpy.civitas.service;

import br.com.mraphaelpy.civitas.exception.RegraDeNegocioException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ImagemUploadService {

    private static final List<String> TIPOS_PERMITIDOS = List.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );
    private static final long TAMANHO_MAXIMO_BYTES = 10 * 1024 * 1024; 

    @Value("${civitas.upload.dir:uploads/imagens}")
    private String uploadDir;

    @Value("${civitas.upload.base-url:http://localhost:8080/imagens}")
    private String baseUrl;

    public String salvar(MultipartFile arquivo) {
        validarArquivo(arquivo);

        String nomeArquivo = gerarNomeUnico(arquivo.getOriginalFilename());
        Path destino = resolverCaminho(nomeArquivo);

        try {
            Files.createDirectories(destino.getParent());
            Files.copy(arquivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            log.info("Imagem salva: {}", destino.toAbsolutePath());
        } catch (IOException e) {
            log.error("Erro ao salvar imagem '{}': {}", nomeArquivo, e.getMessage(), e);
            throw new RegraDeNegocioException("Erro ao salvar imagem. Tente novamente.");
        }

        return baseUrl + "/" + nomeArquivo;
    }

    public String salvarBytes(byte[] bytes, String extensao) {
        String nomeArquivo = UUID.randomUUID() + "." + extensao;
        Path destino = resolverCaminho(nomeArquivo);

        try {
            Files.createDirectories(destino.getParent());
            Files.write(destino, bytes);
            log.info("Imagem (bytes) salva: {}", destino.toAbsolutePath());
        } catch (IOException e) {
            log.error("Erro ao salvar imagem em bytes: {}", e.getMessage(), e);
            throw new RegraDeNegocioException("Erro ao processar imagem recebida.");
        }

        return baseUrl + "/" + nomeArquivo;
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

    private String gerarNomeUnico(String nomeOriginal) {
        String extensao = StringUtils.getFilenameExtension(nomeOriginal);
        return UUID.randomUUID() + (extensao != null ? "." + extensao.toLowerCase() : ".jpg");
    }

    private Path resolverCaminho(String nomeArquivo) {
        return Paths.get(uploadDir).toAbsolutePath().normalize().resolve(nomeArquivo);
    }
}
