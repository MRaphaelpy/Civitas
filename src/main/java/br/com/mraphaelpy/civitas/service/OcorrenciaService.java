package br.com.mraphaelpy.civitas.service;

import br.com.mraphaelpy.civitas.dto.AtualizarStatusDTO;
import br.com.mraphaelpy.civitas.dto.EstatisticasDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaRequestDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaResponseDTO;
import br.com.mraphaelpy.civitas.dto.mapper.OcorrenciaMapper;
import br.com.mraphaelpy.civitas.entity.Ocorrencia;
import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import br.com.mraphaelpy.civitas.exception.RecursoNaoEncontradoException;
import br.com.mraphaelpy.civitas.exception.RegraDeNegocioException;
import br.com.mraphaelpy.civitas.repository.OcorrenciaRepository;
import com.opencsv.CSVWriter;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OcorrenciaService {

    private final OcorrenciaRepository repository;
    private final OcorrenciaMapper mapper;
    private final ClassificacaoService classificacaoService;
    private final ImagemUploadService imagemUploadService;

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

        Ocorrencia salva = repository.save(ocorrencia);
        log.info("Ocorrência criada com ID: {}", salva.getId());
        return mapper.toResponseDTO(salva);
    }

    @Transactional
    public OcorrenciaResponseDTO vincularImagem(Long id, MultipartFile imagem) {
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência", id));

        String url = imagemUploadService.salvar(imagem);
        ocorrencia.setImagemUrl(url);
        Ocorrencia atualizada = repository.save(ocorrencia);

        log.info("Imagem vinculada à ocorrência ID {}: {}", id, url);
        return mapper.toResponseDTO(atualizada);
    }

    @Transactional
    public void vincularImagemUrl(Long id, String imagemUrl) {
        repository.findById(id).ifPresent(ocorrencia -> {
            ocorrencia.setImagemUrl(imagemUrl);
            repository.save(ocorrencia);
            log.info("URL de imagem vinculada à ocorrência ID {}: {}", id, imagemUrl);
        });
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
    public OcorrenciaResponseDTO atualizarStatus(Long id, AtualizarStatusDTO dto) {
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência", id));

        validarTransicaoDeStatus(ocorrencia.getStatus(), dto.getStatus());
        ocorrencia.setStatus(dto.getStatus());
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
    public EstatisticasDTO obterEstatisticas() {
        long total = repository.count();
        Map<String, Long> porStatus = Arrays.stream(StatusOcorrencia.values())
                .collect(Collectors.toMap(Enum::name, repository::countByStatus, (a, b) -> a, LinkedHashMap::new));
        Map<String, Long> porTipo = Arrays.stream(TipoOcorrencia.values())
                .collect(Collectors.toMap(Enum::name, repository::countByTipo, (a, b) -> a, LinkedHashMap::new));
        return EstatisticasDTO.builder().totalOcorrencias(total).porStatus(porStatus).porTipo(porTipo).build();
    }

    @Transactional(readOnly = true)
    public String exportarCsv(StatusOcorrencia status, TipoOcorrencia tipo) {
        Specification<Ocorrencia> spec = construirSpecification(status, tipo, null, null);
        List<Ocorrencia> ocorrencias = repository.findAll(spec);
        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {
            writer.writeNext(new String[]{"id", "descricao", "tipo", "status", "latitude", "longitude",
                    "imagemUrl", "telefoneUsuario", "enderecoAproximado", "dataCriacao", "dataAtualizacao"});
            ocorrencias.forEach(o -> writer.writeNext(new String[]{
                    String.valueOf(o.getId()), o.getDescricao(), o.getTipo().name(), o.getStatus().name(),
                    o.getLatitude() != null ? String.valueOf(o.getLatitude()) : "",
                    o.getLongitude() != null ? String.valueOf(o.getLongitude()) : "",
                    o.getImagemUrl() != null ? o.getImagemUrl() : "",
                    o.getTelefoneUsuario(),
                    o.getEnderecoAproximado() != null ? o.getEnderecoAproximado() : "",
                    o.getDataCriacao() != null ? o.getDataCriacao().toString() : "",
                    o.getDataAtualizacao() != null ? o.getDataAtualizacao().toString() : ""
            }));
        } catch (Exception e) {
            throw new RegraDeNegocioException("Erro ao gerar exportação CSV");
        }
        return sw.toString();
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

    private Specification<Ocorrencia> construirSpecification(StatusOcorrencia status, TipoOcorrencia tipo, LocalDateTime dataInicio, LocalDateTime dataFim) {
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
