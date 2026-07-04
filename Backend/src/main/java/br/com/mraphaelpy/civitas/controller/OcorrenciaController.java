package br.com.mraphaelpy.civitas.controller;

import br.com.mraphaelpy.civitas.dto.AtualizarStatusDTO;
import br.com.mraphaelpy.civitas.dto.CancelarOcorrenciaDTO;
import br.com.mraphaelpy.civitas.dto.EstatisticasDTO;
import br.com.mraphaelpy.civitas.dto.EstatisticasPeriodoDTO;
import br.com.mraphaelpy.civitas.dto.HeatmapPontoDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaRequestDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaResponseDTO;
import br.com.mraphaelpy.civitas.dto.RankingBairroDTO;
import br.com.mraphaelpy.civitas.dto.StatusHistoricoDTO;
import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import br.com.mraphaelpy.civitas.service.OcorrenciaEstatisticasService;
import br.com.mraphaelpy.civitas.service.OcorrenciaExportService;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/ocorrencias")
@RequiredArgsConstructor
@Tag(name = "Ocorrências", description = "Endpoints para gerenciamento de ocorrências urbanas")
public class OcorrenciaController {

    private final OcorrenciaService service;
    private final OcorrenciaEstatisticasService estatisticasService;
    private final OcorrenciaExportService exportService;

    @PostMapping
    @Operation(summary = "Registrar nova ocorrência",
            description = "Cria uma nova ocorrência urbana. O tipo é classificado automaticamente se não fornecido.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ocorrência criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<OcorrenciaResponseDTO> criar(@Valid @RequestBody OcorrenciaRequestDTO dto) {
        log.info("POST /api/v1/ocorrencias");
        return ResponseEntity.status(201).body(service.criar(dto));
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

    @PatchMapping(value = "/{id}/status", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_JSON_VALUE})
    @Operation(summary = "Atualizar status",
            description = "Fluxo válido: ABERTO → EM_ANALISE → RESOLVIDO")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status atualizado"),
            @ApiResponse(responseCode = "422", description = "Transição inválida")
    })
    public ResponseEntity<OcorrenciaResponseDTO> atualizarStatus(
            @PathVariable Long id,
            @Valid AtualizarStatusDTO dto,
            @RequestParam(value = "imagens", required = false) List<MultipartFile> imagens) {
        return ResponseEntity.ok(service.atualizarStatus(id, dto, imagens));
    }

    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Anexar imagem à ocorrência",
            description = "Faz upload de uma foto (JPEG, PNG, WEBP — máx. 10 MB) e vincula à ocorrência.")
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

    @GetMapping("/{id}/imagem")
    @Operation(summary = "Servir imagem", description = "Retorna a imagem da ocorrência diretamente do banco de dados.")
    public ResponseEntity<byte[]> servirImagem(
            @Parameter(description = "ID da ocorrência") @PathVariable Long id) {
        return service.servirImagem(id);
    }

    @GetMapping("/historico/imagem/{imagemId}")
    @Operation(summary = "Servir imagem de histórico", description = "Retorna a imagem de uma alteração de status.")
    public ResponseEntity<byte[]> servirImagemHistorico(@PathVariable Long imagemId) {
        return service.servirImagemHistorico(imagemId);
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
        return ResponseEntity.ok(estatisticasService.obterEstatisticas());
    }

    @GetMapping("/estatisticas/periodo")
    @Operation(summary = "Estatísticas de um período (dias)")
    public ResponseEntity<EstatisticasPeriodoDTO> estatisticasPeriodo(
            @RequestParam(defaultValue = "7") int dias) {
        return ResponseEntity.ok(estatisticasService.obterEstatisticasPeriodo(dias));
    }

    @GetMapping("/geo/heatmap")
    @Operation(summary = "Pontos ponderados para mapa de calor")
    public ResponseEntity<List<HeatmapPontoDTO>> obterHeatmap() {
        return ResponseEntity.ok(estatisticasService.obterHeatmap());
    }

    @GetMapping("/ranking/bairros")
    @Operation(summary = "Ranking de bairros ou endereços com mais ocorrências")
    public ResponseEntity<List<RankingBairroDTO>> rankingBairros(
            @RequestParam(defaultValue = "10") int limite) {
        return ResponseEntity.ok(estatisticasService.obterRankingBairros(limite));
    }

    @GetMapping(value = "/exportar/csv", produces = "text/csv")
    @Operation(summary = "Exportar CSV")
    public ResponseEntity<String> exportarCsv(
            @RequestParam(required = false) StatusOcorrencia status,
            @RequestParam(required = false) TipoOcorrencia tipo) {
        String csv = exportService.exportarCsv(status, tipo);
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

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar ocorrência", description = "Soft delete: marca como CANCELADO e registra responsável, motivo e data.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ocorrência cancelada"),
            @ApiResponse(responseCode = "404", description = "Não encontrada"),
            @ApiResponse(responseCode = "422", description = "Já cancelada")
    })
    public ResponseEntity<OcorrenciaResponseDTO> cancelar(
            @PathVariable Long id,
            @Valid @RequestBody CancelarOcorrenciaDTO dto) {
        return ResponseEntity.ok(service.cancelar(id, dto));
    }

    @GetMapping("/{id}/historico")
    @Operation(summary = "Histórico de status da ocorrência")
    public ResponseEntity<List<StatusHistoricoDTO>> historicoStatus(@PathVariable Long id) {
        return ResponseEntity.ok(service.obterHistoricoStatus(id));
    }
}
