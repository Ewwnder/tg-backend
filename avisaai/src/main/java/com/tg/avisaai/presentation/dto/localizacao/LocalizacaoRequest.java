package com.tg.avisaai.presentation.dto.localizacao;

import jakarta.validation.constraints.NotNull;

public record LocalizacaoRequest(

    @NotNull (message = "Latitude não pode ser nula")
    String latitude,
    @NotNull (message = "Longitude não pode ser nula")
    String longitude

) {

}
