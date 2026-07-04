package br.com.mraphaelpy.civitas.dto;

import br.com.mraphaelpy.civitas.entity.enums.PlataformaOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados de retorno de uma ocorrência urbana")
public class OcorrenciaResponseDTO {

    @Schema(description = "ID único interno da ocorrência", example = "1")
    private Long id;

    @Schema(description = "Protocolo público de acompanhamento", example = "CIV-A3F92B1C")
    private String protocolo;

    @Schema(description = "Descrição do problema")
    private String descricao;

    @Schema(description = "Tipo do problema", example = "BURACO")
    private TipoOcorrencia tipo;

    @Schema(description = "Latitude da ocorrência", example = "-23.550520")
    private Double latitude;

    @Schema(description = "Longitude da ocorrência", example = "-46.633308")
    private Double longitude;

    @Schema(description = "URL da imagem")
    private String imagemUrl;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Data e hora de criação")
    private LocalDateTime dataCriacao;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Data e hora da última atualização")
    private LocalDateTime dataAtualizacao;

    @Schema(description = "Status atual da ocorrência", example = "ABERTO")
    private StatusOcorrencia status;

    @Schema(description = "Telefone do usuário que registrou")
    private String telefoneUsuario;

    @Schema(description = "Endereço aproximado", example = "Rua Augusta, 1200, São Paulo - SP")
    private String enderecoAproximado;

    @Schema(description = "Plataforma de origem", example = "WHATSAPP")
    private PlataformaOcorrencia plataforma;

    @Schema(description = "Indica se a ocorrência possui imagem vinculada", example = "true")
    private boolean temImagem;

    @Schema(description = "Nome de quem cancelou a ocorrência")
    private String canceladoPor;

    @Schema(description = "Motivo do cancelamento")
    private String motivoCancelamento;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Data e hora do cancelamento")
    private java.time.LocalDateTime dataCancelamento;
}
