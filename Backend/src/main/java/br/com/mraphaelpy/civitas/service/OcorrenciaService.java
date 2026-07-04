package br.com.mraphaelpy.civitas.service;

import br.com.mraphaelpy.civitas.dto.AtualizarStatusDTO;
import br.com.mraphaelpy.civitas.dto.CancelarOcorrenciaDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaRequestDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaResponseDTO;
import br.com.mraphaelpy.civitas.dto.StatusHistoricoDTO;
import br.com.mraphaelpy.civitas.dto.mapper.OcorrenciaMapper;
import br.com.mraphaelpy.civitas.entity.Ocorrencia;
import br.com.mraphaelpy.civitas.entity.StatusHistorico;
import br.com.mraphaelpy.civitas.entity.StatusHistoricoImagem;
import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import br.com.mraphaelpy.civitas.exception.RecursoNaoEncontradoException;
import br.com.mraphaelpy.civitas.exception.RegraDeNegocioException;
import br.com.mraphaelpy.civitas.repository.OcorrenciaRepository;
import br.com.mraphaelpy.civitas.repository.StatusHistoricoImagemRepository;
import br.com.mraphaelpy.civitas.repository.StatusHistoricoRepository;
import br.com.mraphaelpy.civitas.service.notificacao.Notificador;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OcorrenciaService {

    private final OcorrenciaRepository repository;
    private final OcorrenciaMapper mapper;
    private final ClassificacaoService classificacaoService;
    private final ImagemUploadService imagemUploadService;
    private final StatusHistoricoRepository statusHistoricoRepository;
    private final StatusHistoricoImagemRepository statusHistoricoImagemRepository;
    private final GeocodingService geocodingService;
    private final List<Notificador> notificadores;

    @Value("${civitas.api.base-url:http://localhost:8080/api/v1/ocorrencias}")
    private String ocorrenciasBaseUrl;

    @Transactional
    public OcorrenciaResponseDTO criar(OcorrenciaRequestDTO dto) {
        log.info("Criando nova ocorrência para telefone: {}", dto.getTelefoneUsuario());

        Ocorrencia ocorrencia = mapper.toEntity(dto);
        ocorrencia.setStatus(StatusOcorrencia.ABERTO);

        if (ocorrencia.getTipo() == null) {
            TipoOcorrencia tipoClassificado = classificacaoService.classificar(dto.getDescricao());
            ocorrencia.setTipo(tipoClassificado);
            log.info("Tipo classificado automaticamente: {}", tipoClassificado);
        }

        boolean latitudeInvalida = ocorrencia.getLatitude() == null || Double.compare(ocorrencia.getLatitude(), 0D) == 0;
        boolean longitudeInvalida = ocorrencia.getLongitude() == null || Double.compare(ocorrencia.getLongitude(), 0D) == 0;

        if ((latitudeInvalida || longitudeInvalida) && StringUtils.hasText(ocorrencia.getEnderecoAproximado())) {
            GeocodingService.Coordenada coord = geocodingService.obterCoordenadas(ocorrencia.getEnderecoAproximado());
            if (coord != null) {
                ocorrencia.setLatitude(coord.latitude());
                ocorrencia.setLongitude(coord.longitude());
            }
        }

        if (!latitudeInvalida && !longitudeInvalida && !StringUtils.hasText(ocorrencia.getEnderecoAproximado())) {
            String endereco = geocodingService.obterEnderecoAproximado(ocorrencia.getLatitude(), ocorrencia.getLongitude());
            if (StringUtils.hasText(endereco)) {
                ocorrencia.setEnderecoAproximado(endereco);
            }
        }

        Ocorrencia salva = repository.save(ocorrencia);
        log.info("Ocorrência criada com ID: {}", salva.getId());
        return mapper.toResponseDTO(salva);
    }

    @Transactional
    public OcorrenciaResponseDTO vincularImagem(Long id, MultipartFile imagem) {
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência", id));

        imagemUploadService.processar(imagem).ifPresent(imagemProcessada -> {
            String url = ocorrenciasBaseUrl + "/" + id + "/imagem";
            ocorrencia.setImagemDados(imagemProcessada.bytes());
            ocorrencia.setImagemContentType(imagemProcessada.contentType());
            ocorrencia.setImagemUrl(url);
            log.info("Imagem vinculada à ocorrência ID {}: {}", id, url);
        });

        return mapper.toResponseDTO(repository.save(ocorrencia));
    }

    @Transactional
    public void vincularImagemUrl(Long id, String imagemUrl) {
        repository.findById(id).ifPresent(ocorrencia -> {
            ocorrencia.setImagemUrl(imagemUrl);
            repository.save(ocorrencia);
            log.info("URL de imagem vinculada à ocorrência ID {}: {}", id, imagemUrl);
        });
    }

    @Transactional
    public void vincularImagemDados(Long id, byte[] imagemDados, String contentType) {
        if (imagemDados == null || imagemDados.length == 0) return;

        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência", id));

        ocorrencia.setImagemDados(imagemDados);
        ocorrencia.setImagemContentType(contentType);
        ocorrencia.setImagemUrl(ocorrenciasBaseUrl + "/" + id + "/imagem");
        repository.save(ocorrencia);

        log.info("Imagem em bytes vinculada à ocorrência ID {}", id);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> servirImagem(Long id) {
        return repository.findById(id)
                .filter(o -> o.getImagemDados() != null && o.getImagemDados().length > 0)
                .map(this::respostaImagem)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> servirImagemHistorico(Long imagemId) {
        return statusHistoricoImagemRepository.findById(imagemId)
                .map(img -> {
                    String contentType = img.getImagemContentType();
                    if (contentType == null || contentType.isBlank()) {
                        contentType = MediaType.IMAGE_JPEG_VALUE;
                    }
                    return ResponseEntity.ok()
                            .contentType(MediaType.parseMediaType(contentType))
                            .body(img.getImagemDados());
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private ResponseEntity<byte[]> respostaImagem(Ocorrencia ocorrencia) {
        String contentType = ocorrencia.getImagemContentType();
        if (contentType == null || contentType.isBlank()) {
            contentType = MediaType.IMAGE_JPEG_VALUE;
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(ocorrencia.getImagemDados());
    }

    @Transactional(readOnly = true)
    public Page<OcorrenciaResponseDTO> listar(
            StatusOcorrencia status, TipoOcorrencia tipo,
            LocalDateTime dataInicio, LocalDateTime dataFim, Pageable pageable) {
        Specification<Ocorrencia> spec = construirSpecification(status, tipo, dataInicio, dataFim);
        return repository.findAll(spec, pageable).map(mapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public OcorrenciaResponseDTO buscarPorId(Long id) {
        return repository.findById(id)
                .map(mapper::toResponseDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência", id));
    }

    @Transactional
    public OcorrenciaResponseDTO atualizarStatus(Long id, AtualizarStatusDTO dto, List<MultipartFile> imagens) {
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência", id));

        validarTransicaoDeStatus(ocorrencia.getStatus(), dto.getStatus());
        validarDadosAuditoriaStatus(dto);

        StatusHistorico historico = StatusHistorico.builder()
                .ocorrencia(ocorrencia)
                .statusAnterior(ocorrencia.getStatus())
                .statusNovo(dto.getStatus())
                .responsavelNome(dto.getResponsavelNome() != null ? dto.getResponsavelNome().trim() : "")
                .provaTexto(dto.getProvaTexto() != null ? dto.getProvaTexto().trim() : "")
                .provaImagemUrl(StringUtils.hasText(dto.getProvaImagemUrl()) ? dto.getProvaImagemUrl().trim() : null)
                .build();

        if (imagens != null && !imagens.isEmpty()) {
            for (MultipartFile img : imagens) {
                if (img.isEmpty()) continue;
                try {
                    StatusHistoricoImagem histImg = StatusHistoricoImagem.builder()
                            .statusHistorico(historico)
                            .imagemDados(img.getBytes())
                            .imagemContentType(img.getContentType())
                            .build();
                    historico.getImagens().add(histImg);
                } catch (Exception e) {
                    log.error("Erro ao ler imagem de histórico", e);
                }
            }
        }

        statusHistoricoRepository.save(historico);
        ocorrencia.setStatus(dto.getStatus());
        Ocorrencia salva = repository.save(ocorrencia);

        if (dto.getStatus() == StatusOcorrencia.RESOLVIDO && StringUtils.hasText(salva.getTelefoneUsuario())) {
            enviarNotificacaoConclusao(salva, historico);
        }

        return mapper.toResponseDTO(salva);
    }

    @Transactional
    public OcorrenciaResponseDTO cancelar(Long id, CancelarOcorrenciaDTO dto) {
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência", id));

        if (ocorrencia.getStatus() == StatusOcorrencia.CANCELADO) {
            throw new RegraDeNegocioException("Ocorrência já está cancelada.");
        }

        ocorrencia.setStatus(StatusOcorrencia.CANCELADO);
        ocorrencia.setCanceladoPor(dto.getCanceladoPor());
        ocorrencia.setMotivoCancelamento(dto.getMotivo());
        ocorrencia.setDataCancelamento(LocalDateTime.now());

        log.info("Ocorrência #{} cancelada por '{}'. Motivo: {}", id, dto.getCanceladoPor(), dto.getMotivo());
        return mapper.toResponseDTO(repository.save(ocorrencia));
    }

    @Transactional(readOnly = true)
    public List<OcorrenciaResponseDTO> buscarPorRaio(Double lat, Double lon, Double raioKm) {
        return mapper.toResponseDTOList(repository.findByRaioKm(lat, lon, raioKm));
    }

    @Transactional(readOnly = true)
    public List<OcorrenciaResponseDTO> buscarPorBoundingBox(Double latMin, Double latMax, Double lonMin, Double lonMax) {
        return mapper.toResponseDTOList(repository.findByBoundingBox(latMin, latMax, lonMin, lonMax));
    }

    @Transactional(readOnly = true)
    public List<StatusHistoricoDTO> obterHistoricoStatus(Long id) {
        return statusHistoricoRepository.findByOcorrenciaIdOrderByDataAlteracaoDesc(id).stream()
                .map(historico -> {
                    List<String> imagensUrl = historico.getImagens().stream()
                            .map(img -> ocorrenciasBaseUrl + "/historico/imagem/" + img.getId())
                            .collect(Collectors.toList());
                    return StatusHistoricoDTO.builder()
                            .id(historico.getId())
                            .statusAnterior(historico.getStatusAnterior())
                            .statusNovo(historico.getStatusNovo())
                            .responsavelNome(historico.getResponsavelNome())
                            .provaTexto(historico.getProvaTexto())
                            .provaImagemUrl(historico.getProvaImagemUrl())
                            .imagensUrl(imagensUrl)
                            .dataAlteracao(historico.getDataAlteracao())
                            .build();
                })
                .collect(Collectors.toList());
    }

    private void enviarNotificacaoConclusao(Ocorrencia ocorrencia, StatusHistorico historico) {
        notificadores.stream()
                .filter(n -> n.getPlataforma() == ocorrencia.getPlataforma())
                .findFirst()
                .ifPresent(n -> {
                    try {
                        n.notificarConclusao(ocorrencia, historico);
                    } catch (Exception e) {
                        log.error("Erro ao enviar notificação de conclusão para ocorrência {}: {}", ocorrencia.getId(), e.getMessage());
                    }
                });
    }

    private void validarTransicaoDeStatus(StatusOcorrencia atual, StatusOcorrencia novo) {
        if (atual == StatusOcorrencia.RESOLVIDO && novo != StatusOcorrencia.RESOLVIDO) {
            throw new RegraDeNegocioException("Não é possível alterar o status de uma ocorrência já RESOLVIDA.");
        }
        if (atual == StatusOcorrencia.ABERTO && novo == StatusOcorrencia.RESOLVIDO) {
            throw new RegraDeNegocioException(
                    "Uma ocorrência ABERTA precisa passar por EM_ANALISE antes de ser marcada como RESOLVIDA.");
        }
    }

    private void validarDadosAuditoriaStatus(AtualizarStatusDTO dto) {
        if (dto.getStatus() == StatusOcorrencia.ABERTO) return;
        if (!StringUtils.hasText(dto.getResponsavelNome())) {
            throw new RegraDeNegocioException("Informe o responsável pela análise/conclusão.");
        }
        if (!StringUtils.hasText(dto.getProvaTexto())) {
            throw new RegraDeNegocioException("Informe a prova textual do que foi realizado.");
        }
    }

    private Specification<Ocorrencia> construirSpecification(StatusOcorrencia status, TipoOcorrencia tipo,
                                                              LocalDateTime dataInicio, LocalDateTime dataFim) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (tipo != null) predicates.add(cb.equal(root.get("tipo"), tipo));
            if (dataInicio != null) predicates.add(cb.greaterThanOrEqualTo(root.get("dataCriacao"), dataInicio));
            if (dataFim != null) predicates.add(cb.lessThanOrEqualTo(root.get("dataCriacao"), dataFim));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
