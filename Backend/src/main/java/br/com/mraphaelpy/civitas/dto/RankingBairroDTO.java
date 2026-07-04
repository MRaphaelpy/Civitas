package br.com.mraphaelpy.civitas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ranking de bairros")
public class RankingBairroDTO {

    @Schema(description = "Endereço ou Bairro extraído")
    private String enderecoAproximado;
    
    @Schema(description = "Total de ocorrências na região")
    private Long total;
}
