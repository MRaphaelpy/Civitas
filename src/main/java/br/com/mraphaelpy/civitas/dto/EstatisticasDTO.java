package br.com.mraphaelpy.civitas.dto;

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
}
