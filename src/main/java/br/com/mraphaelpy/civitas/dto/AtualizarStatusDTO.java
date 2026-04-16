package br.com.mraphaelpy.civitas.dto;

import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payload para atualização de status da ocorrência")
public class AtualizarStatusDTO {

    @NotNull(message = "O status é obrigatório")
    @Schema(description = "Novo status da ocorrência", example = "EM_ANALISE", allowableValues = {"ABERTO", "EM_ANALISE", "RESOLVIDO"})
    private StatusOcorrencia status;
}
