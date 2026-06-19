package br.com.mraphaelpy.civitas.service;

import br.com.mraphaelpy.civitas.dto.EstatisticasDTO;
import br.com.mraphaelpy.civitas.dto.EstatisticasPeriodoDTO;
import br.com.mraphaelpy.civitas.dto.HeatmapPontoDTO;
import br.com.mraphaelpy.civitas.dto.RankingBairroDTO;
import br.com.mraphaelpy.civitas.entity.Ocorrencia;
import br.com.mraphaelpy.civitas.entity.enums.PlataformaOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import br.com.mraphaelpy.civitas.repository.OcorrenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OcorrenciaEstatisticasService {

    private final OcorrenciaRepository repository;

    @Transactional(readOnly = true)
    public EstatisticasDTO obterEstatisticas() {
        long total = repository.count();
        Map<String, Long> porStatus = Arrays.stream(StatusOcorrencia.values())
                .collect(Collectors.toMap(Enum::name, repository::countByStatus, (a, b) -> a, LinkedHashMap::new));
        Map<String, Long> porTipo = Arrays.stream(TipoOcorrencia.values())
                .collect(Collectors.toMap(Enum::name, repository::countByTipo, (a, b) -> a, LinkedHashMap::new));
        Map<String, Long> porPlataforma = Arrays.stream(PlataformaOcorrencia.values())
                .collect(Collectors.toMap(Enum::name, repository::countByPlataforma, (a, b) -> a, LinkedHashMap::new));

        Map<String, Double> tempoMedioResolucaoDiasPorTipo = new LinkedHashMap<>();
        repository.findTempoMedioResolucaoDiasPorTipo().forEach(row -> {
            if (row[0] == null || row[1] == null) return;
            String tipo = String.valueOf(row[0]);
            double mediaDias = ((Number) row[1]).doubleValue();
            tempoMedioResolucaoDiasPorTipo.put(tipo, Math.round(mediaDias * 100.0) / 100.0);
        });

        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioMesAtual = hoje.withDayOfMonth(1).atStartOfDay();
        LocalDateTime inicioMesPassado = hoje.minusMonths(1).withDayOfMonth(1).atStartOfDay();
        LocalDateTime fimMesPassado = inicioMesAtual.minusNanos(1);

        long criadasMesAtual = repository.countByDataCriacaoBetween(inicioMesAtual, LocalDateTime.now());
        long criadasMesPassado = repository.countByDataCriacaoBetween(inicioMesPassado, fimMesPassado);

        return EstatisticasDTO.builder()
                .totalOcorrencias(total)
                .porStatus(porStatus)
                .porTipo(porTipo)
                .porPlataforma(porPlataforma)
                .tempoMedioResolucaoDiasPorTipo(tempoMedioResolucaoDiasPorTipo)
                .criadasMesAtual(criadasMesAtual)
                .criadasMesPassado(criadasMesPassado)
                .ultimaAtualizacao(LocalDateTime.now())
                .build();
    }

    @Transactional(readOnly = true)
    public EstatisticasPeriodoDTO obterEstatisticasPeriodo(int dias) {
        LocalDateTime dataCorte = LocalDateTime.now().minusDays(dias);
        List<Ocorrencia> ocorrencias = repository.findByDataCriacaoAfter(dataCorte);

        Map<String, Long> porStatus = ocorrencias.stream()
                .collect(Collectors.groupingBy(o -> o.getStatus().name(), Collectors.counting()));
        Map<String, Long> porTipo = ocorrencias.stream()
                .collect(Collectors.groupingBy(o -> o.getTipo().name(), Collectors.counting()));
        Map<String, Long> porPlataforma = ocorrencias.stream()
                .collect(Collectors.groupingBy(o -> o.getPlataforma().name(), Collectors.counting()));

        return EstatisticasPeriodoDTO.builder()
                .periodo("Últimos " + dias + " dias")
                .totalOcorrencias(ocorrencias.size())
                .porStatus(porStatus)
                .porTipo(porTipo)
                .porPlataforma(porPlataforma)
                .build();
    }

    @Transactional(readOnly = true)
    public List<HeatmapPontoDTO> obterHeatmap() {
        return repository.findHeatmapPontosRaw().stream()
                .map(row -> new HeatmapPontoDTO(
                        ((Number) row[0]).doubleValue(),
                        ((Number) row[1]).doubleValue(),
                        ((Number) row[2]).longValue()
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RankingBairroDTO> obterRankingBairros(int limite) {
        return repository.findRankingBairros(PageRequest.of(0, limite));
    }
}
