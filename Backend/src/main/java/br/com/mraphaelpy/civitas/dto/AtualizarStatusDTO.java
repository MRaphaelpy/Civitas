package br.com.mraphaelpy.civitas.dto;

import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

    @Size(max = 120, message = "O nome do responsável deve ter no máximo 120 caracteres")
    @Schema(description = "Nome de quem realizou a mudança de status", example = "Ana Paula Souza")
    private String responsavelNome;

    @Size(max = 3000, message = "A prova em texto deve ter no máximo 3000 caracteres")
    @Schema(description = "Evidência textual do andamento/conclusão", example = "Solicitação encaminhada para equipe de manutenção. Ordem de serviço #9812 aberta.")
    private String provaTexto;

    @Size(max = 500, message = "A URL da prova em imagem deve ter no máximo 500 caracteres")
    @Schema(description = "Link da imagem de comprovação (opcional)", example = "https://cdn.civitas.app/provas/ocorrencia-42-pos-atendimento.jpg")
    private String provaImagemUrl;
}
