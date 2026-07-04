package br.com.mraphaelpy.civitas.dto;

import br.com.mraphaelpy.civitas.entity.enums.PlataformaOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para criação de uma nova ocorrência urbana")
public class OcorrenciaRequestDTO {

    @NotBlank(message = "A descrição é obrigatória")
    @Size(min = 10, max = 2000, message = "A descrição deve ter entre 10 e 2000 caracteres")
    @Schema(description = "Descrição detalhada do problema", example = "Buraco enorme na calçada causando risco de queda")
    private String descricao;

    @Schema(description = "Tipo do problema (se null, será classificado automaticamente)", example = "BURACO")
    private TipoOcorrencia tipo;

    @Schema(description = "Latitude da ocorrência", example = "-23.550520")
    private Double latitude;

    @Schema(description = "Longitude da ocorrência", example = "-46.633308")
    private Double longitude;

    @Schema(description = "URL de imagem da ocorrência", example = "https://storage.civitas.app/images/123.jpg")
    private String imagemUrl;

    @NotBlank(message = "O telefone do usuário é obrigatório")
    @Pattern(regexp = "^\\+?[1-9]\\d{7,14}$", message = "Telefone em formato inválido")
    @Schema(description = "Telefone do usuário (com DDD e código do país)", example = "5511999990001")
    private String telefoneUsuario;

    @Schema(description = "Endereço aproximado (preenchimento opcional)", example = "Rua Augusta, 1200, São Paulo - SP")
    private String enderecoAproximado;

    @Schema(description = "Plataforma de onde a ocorrência foi gerada", example = "API")
    @Builder.Default
    private PlataformaOcorrencia plataforma = PlataformaOcorrencia.API;
}
