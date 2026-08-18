package com.tg.avisaai.presentation.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ValidarCodigoRequest(
    @Email
    @NotNull
    String email,

    @NotNull
    @Size(min = 6, max=6)
    String codigo
) {
    
}
