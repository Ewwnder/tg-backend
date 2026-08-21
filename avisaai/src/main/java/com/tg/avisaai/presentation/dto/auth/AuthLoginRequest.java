package com.tg.avisaai.presentation.dto.auth;

import com.tg.avisaai.infrastructure.validations.password.Password;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


@Schema(description = "DTO de requisição para se autenticar no sistema")
public record AuthLoginRequest(
    @Schema(description = "E-mail ou CPF cadastrado do usuário",  examples = {"example@example.com", "001.002.003-98"})
    @NotNull(message = "O login não pode ser nulo")
    String login,

    @Schema(description = "Senha cadastrada do usuário. Deve seguir o padrão pré-estabelecido", example = "12345Aa!")
    @NotBlank(message = "A senhan não pode ser nula")
    String senha
) {

}
