package br.com.mraphaelpy.civitas.controller;

import br.com.mraphaelpy.civitas.dto.AtualizarStatusDTO;
import br.com.mraphaelpy.civitas.dto.EstatisticasDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaRequestDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaResponseDTO;
import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import br.com.mraphaelpy.civitas.repository.OcorrenciaRepository;
import br.com.mraphaelpy.civitas.service.ImagemUploadService;
import br.com.mraphaelpy.civitas.service.OcorrenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/ocorrencias")
@RequiredArgsConstructor
@Tag(name = "Ocorrências", description = "Endpoints para gerenciamento de ocorrências urbanas")
public class OcorrenciaController {

    private final OcorrenciaService service;
    private final ImagemUploadService imagemUploadService;
    private final OcorrenciaRepository ocorrenciaRepository;

    @Value("${civitas.upload.dir:uploads/imagens}")
    private String uploadDir;

    @PostMapping
    @Operation(summary = "Registrar nova ocorrência",
            description = "Cria uma nova ocorrência urbana. O tipo é classificado automaticamente se não fornecido.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ocorrência criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<OcorrenciaResponseDTO> criar(@Valid @RequestBody OcorrenciaRequestDTO dto) {
        log.info("POST /api/v1/ocorrencias");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @GetMapping
    @Operation(summary = "Listar ocorrências",
            description = "Lista com filtros opcionais de status, tipo e data. Suporta paginação.")
    public ResponseEntity<Page<OcorrenciaResponseDTO>> listar(
            @RequestParam(required = false) StatusOcorrencia status,
            @RequestParam(required = false) TipoOcorrencia tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @PageableDefault(size = 20, sort = "dataCriacao") Pageable pageable) {
        return ResponseEntity.ok(service.listar(status, tipo, dataInicio, dataFim, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar ocorrência por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ocorrência encontrada"),
            @ApiResponse(responseCode = "404", description = "Não encontrada")
    })
    public ResponseEntity<OcorrenciaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualizar status",
            description = "Fluxo válido: ABERTO → EM_ANALISE → RESOLVIDO")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status atualizado"),
            @ApiResponse(responseCode = "422", description = "Transição inválida")
    })
    public ResponseEntity<OcorrenciaResponseDTO> atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusDTO dto) {
        return ResponseEntity.ok(service.atualizarStatus(id, dto));
    }

    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Anexar imagem à ocorrência",
            description = "Faz upload de uma foto (JPEG, PNG, WEBP — máx. 10 MB) e vincula à ocorrência. " +
                          "A URL da imagem é salva no campo `imagemUrl` da ocorrência."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imagem vinculada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Arquivo inválido ou muito grande"),
            @ApiResponse(responseCode = "404", description = "Ocorrência não encontrada")
    })
    public ResponseEntity<OcorrenciaResponseDTO> uploadImagem(
            @Parameter(description = "ID da ocorrência") @PathVariable Long id,
            @Parameter(description = "Arquivo de imagem (JPEG, PNG ou WEBP, máx. 10 MB)", required = true,
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE))
            @RequestParam("imagem") MultipartFile imagem) {

        log.info("POST /api/v1/ocorrencias/{}/imagem - arquivo: {} ({} bytes)",
                id, imagem.getOriginalFilename(), imagem.getSize());

        return ResponseEntity.ok(service.vincularImagem(id, imagem));
    }

    @GetMapping("/imagens/{nomeArquivo:.+}")
    @Operation(summary = "Servir imagem", description = "Retorna o arquivo de imagem salvo pelo upload.")
    public ResponseEntity<Resource> serviarImagem(
            @Parameter(description = "Nome do arquivo de imagem") @PathVariable String nomeArquivo) {

        try {
            Path caminho = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(nomeArquivo);
            Resource resource = new UrlResource(caminho.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = determinarContentType(nomeArquivo);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nomeArquivo + "\"")
                    .body(resource);

        } catch (MalformedURLException e) {
            log.error("URL de imagem inválida: {}", nomeArquivo);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/geo/raio")
    @Operation(summary = "Buscar por raio geográfico (km)")
    public ResponseEntity<List<OcorrenciaResponseDTO>> buscarPorRaio(
            @RequestParam Double lat,
            @RequestParam Double lon,
            @RequestParam Double raioKm) {
        return ResponseEntity.ok(service.buscarPorRaio(lat, lon, raioKm));
    }

    @GetMapping("/geo/bbox")
    @Operation(summary = "Buscar por bounding box")
    public ResponseEntity<List<OcorrenciaResponseDTO>> buscarPorBoundingBox(
            @RequestParam Double latMin, @RequestParam Double latMax,
            @RequestParam Double lonMin, @RequestParam Double lonMax) {
        return ResponseEntity.ok(service.buscarPorBoundingBox(latMin, latMax, lonMin, lonMax));
    }

    @GetMapping("/estatisticas")
    @Operation(summary = "Estatísticas gerais — totais por status e tipo")
    public ResponseEntity<EstatisticasDTO> estatisticas() {
        return ResponseEntity.ok(service.obterEstatisticas());
    }

    @GetMapping(value = "/exportar/csv", produces = "text/csv")
    @Operation(summary = "Exportar CSV")
    public ResponseEntity<String> exportarCsv(
            @RequestParam(required = false) StatusOcorrencia status,
            @RequestParam(required = false) TipoOcorrencia tipo) {
        String csv = service.exportarCsv(status, tipo);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=civitas-ocorrencias.csv");
        return ResponseEntity.ok().headers(headers).contentType(MediaType.parseMediaType("text/csv; charset=UTF-8")).body(csv);
    }

    @GetMapping(value = "/exportar/json", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Exportar JSON completo")
    public ResponseEntity<List<OcorrenciaResponseDTO>> exportarJson(
            @RequestParam(required = false) StatusOcorrencia status,
            @RequestParam(required = false) TipoOcorrencia tipo) {
        return ResponseEntity.ok(service.listar(status, tipo, null, null, Pageable.unpaged()).getContent());
    }

    private String determinarContentType(String nomeArquivo) {
        String lower = nomeArquivo.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }
}
