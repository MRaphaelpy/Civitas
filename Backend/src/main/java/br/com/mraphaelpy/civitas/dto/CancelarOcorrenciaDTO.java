package br.com.mraphaelpy.civitas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CancelarOcorrenciaDTO {

    @NotBlank(message = "O nome de quem cancelou é obrigatório")
    @Size(max = 120)
    private String canceladoPor;

    @NotBlank(message = "O motivo do cancelamento é obrigatório")
    @Size(min = 10, max = 500, message = "O motivo deve ter entre 10 e 500 caracteres")
    private String motivo;
}
