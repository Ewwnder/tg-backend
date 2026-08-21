package com.tg.avisaai.presentation.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ValidarCodigoRequest(
    @Email (message = "O e-mail deve seguir o padrão, email@example.com")
    @NotNull
    String email,

    @NotNull(message = "O código não pode ser nulo ou vazio, verifique seu e-mail e envie o código")
    @Size(min = 6, max=6)
    String codigo
) {
    
}
