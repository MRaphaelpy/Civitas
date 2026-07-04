package br.com.mraphaelpy.civitas.dto;

import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "Histórico de mudança de status")
public class StatusHistoricoDTO {

    private Long id;
    
    @Schema(description = "Status antes da alteração")
    private StatusOcorrencia statusAnterior;

    @Schema(description = "Status após a alteração")
    private StatusOcorrencia statusNovo;

    @Schema(description = "Nome de quem realizou a alteração", example = "Ana Paula Souza")
    private String responsavelNome;

    @Schema(description = "Comprovação textual do andamento/conclusão")
    private String provaTexto;

    @Schema(description = "Imagem de comprovação (URL externa opcional)")
    private String provaImagemUrl;

    @Schema(description = "URLs das imagens múltiplas anexadas", example = "['/api/v1/ocorrencias/historico/imagem/1']")
    private List<String> imagensUrl;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Quando o status foi alterado")
    private LocalDateTime dataAlteracao;
}
