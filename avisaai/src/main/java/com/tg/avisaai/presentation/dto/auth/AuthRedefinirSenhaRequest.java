package com.tg.avisaai.presentation.dto.auth;

import org.springframework.context.annotation.Description;

import com.tg.avisaai.infrastructure.validations.password.Password;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema (description = "DTO para redefinição de senha")
public record AuthRedefinirSenhaRequest(
        @NotBlank
        @Schema (description = "Token incluído no link enviado no e-mail de redefinição de senha",
                example = ""
        )
        String token,
        
        @NotBlank
        @Password
        @Schema (description = "Nova senha a ser cadastrada, deve seguir o padrão estabelecido", example = "12345Aa!")
        String novaSenha,
        
        @NotBlank
        @Schema (description = "Confirmação da nova senha, deve bater com a informada previamente",
                example = "12345Aa!"
        )
        @Password(message = "A confirmação da nova senha não segue o padrão")
        String novaSenhaConfirm
) {
}
