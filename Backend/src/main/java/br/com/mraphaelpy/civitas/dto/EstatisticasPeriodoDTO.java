package br.com.mraphaelpy.civitas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
@Schema(description = "Estatísticas de um período específico")
public class EstatisticasPeriodoDTO {

    @Schema(description = "Período analisado (ex: últimos 7 dias)")
    private String periodo;
    
    private long totalOcorrencias;
    private Map<String, Long> porStatus;
    private Map<String, Long> porTipo;
    private Map<String, Long> porPlataforma;
}
