package br.com.mraphaelpy.civitas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ponto ponderado para Heatmap")
public class HeatmapPontoDTO {

    private Double latitude;
    private Double longitude;
    
    @Schema(description = "Peso do ponto (quantidade de ocorrências próximas)")
    private Long peso;
}
