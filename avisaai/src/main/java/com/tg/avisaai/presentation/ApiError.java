package com.tg.avisaai.presentation;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema (description = "DTO de erros da API, a mensagem muda de acordo com a exceção lançada")
public class ApiError {

    @Schema (description = "Momento em que o erro ocorreu seguindo a formatação: ano-mês-dia 'T' hora-minutos-segundos fuso-horário",
        example = "2026-10-14T12:27:32-03:00"
    )
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime timestamp;

    @Schema (description = "O código do erro gerado, seguindo os padrões HTTP", example = "401")
    private int status;

    @Schema (description = "O tipo de erro gerado, seguindo os padrões HTTP", example = "Unauthorized")
    private String error;

    @Schema (description = "A mensagem do erro gerado de acordo com a exceção lançada", example = "Formato do Token inválido. Deve começar com 'Bearer '")
    private String message;

    @Schema (description = "Qual rota deu erro", example = "/usuario/me")
    private String path;

    public ApiError(int status, String error, String message, String path) {
        this.timestamp = OffsetDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }
}