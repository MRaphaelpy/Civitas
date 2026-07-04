package br.com.mraphaelpy.civitas.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "Estrutura de resposta de erro padronizada")
public class ApiErrorResponse {

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Timestamp do erro")
    private LocalDateTime timestamp;

    @Schema(description = "Código HTTP", example = "400")
    private int status;

    @Schema(description = "Tipo/código do erro", example = "VALIDATION_ERROR")
    private String error;

    @Schema(description = "Mensagem descritiva do erro")
    private String message;

    @Schema(description = "Path da requisição que gerou o erro")
    private String path;

    @Schema(description = "Lista de erros de validação (se aplicável)")
    private List<String> errors;
}
