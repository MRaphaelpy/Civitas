package br.com.mraphaelpy.civitas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Estatísticas gerais das ocorrências")
public class EstatisticasDTO {

    @Schema(description = "Total de ocorrências no sistema")
    private long totalOcorrencias;

    @Schema(description = "Ocorrências por status")
    private Map<String, Long> porStatus;

    @Schema(description = "Ocorrências por tipo")
    private Map<String, Long> porTipo;

    @Schema(description = "Ocorrências por plataforma")
    private Map<String, Long> porPlataforma;

    @Schema(description = "Tempo médio de resolução em dias por tipo de ocorrência")
    private Map<String, Double> tempoMedioResolucaoDiasPorTipo;

    @Schema(description = "Total de ocorrências criadas no mês atual")
    private long criadasMesAtual;

    @Schema(description = "Total de ocorrências criadas no mês passado")
    private long criadasMesPassado;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Data e hora da geração das estatísticas")
    private java.time.LocalDateTime ultimaAtualizacao;
}
