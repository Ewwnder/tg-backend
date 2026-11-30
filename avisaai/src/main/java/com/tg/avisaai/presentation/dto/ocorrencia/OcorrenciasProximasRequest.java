package com.tg.avisaai.presentation.dto.ocorrencia;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OcorrenciasProximasRequest(
    @NotBlank(message = "O id da categoria não pode ser vazio")
    String categoriaId,

    @NotNull  (message = "A latitude não pode ser nula")
    Double latitude,

    @NotNull(message = "A longitude não pode ser nula")
    Double longitude
) {
    
}
