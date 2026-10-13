package com.tg.avisaai.presentation.dto.auth;

import com.tg.avisaai.infrastructure.validations.password.Password;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AuthRedefinirSenhaRequest(
        @NotBlank
        String token,
        @NotBlank
        @Password
        String novaSenha,
        @NotBlank
        @Password(message = "A confirmação da nova senha não segue o padrão")
        String novaSenhaConfirm
) {
}
