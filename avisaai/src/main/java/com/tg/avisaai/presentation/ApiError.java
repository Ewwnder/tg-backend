package com.tg.avisaai.presentation;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "DTO padronizado de erros da API.")
public class ApiError {

    @Schema(
        description = "Momento em que o erro ocorreu.",
        example = "2026-10-14T12:27:32-03:00"
    )
    @JsonFormat(
        shape = JsonFormat.Shape.STRING,
        pattern = "yyyy-MM-dd'T'HH:mm:ssXXX"
    )
    private final OffsetDateTime timestamp;

    @Schema(
        description = "Código HTTP do erro.",
        example = "400"
    )
    private final int status;

    @Schema(
        description = "Tipo de erro conforme o padrão HTTP.",
        example = "Bad Request"
    )
    private final String error;

    @Schema(
        description = "Mensagem explicativa do erro.",
        example = "A descrição deve possuir no mínimo 10 caracteres."
    )
    private final String message;

    @Schema(
        description = "Rota em que ocorreu o erro.",
        example = "/ocorrencia"
    )
    private final String path;

    public ApiError(
            int status,
            String error,
            String message,
            String path) {

        this.timestamp = OffsetDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }
}