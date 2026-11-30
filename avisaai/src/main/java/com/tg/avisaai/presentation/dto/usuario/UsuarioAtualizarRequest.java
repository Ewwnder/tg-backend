package com.tg.avisaai.presentation.dto.usuario;


import com.tg.avisaai.infrastructure.validations.password.Password;
import com.tg.avisaai.infrastructure.validations.phone.PhoneNumber;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UsuarioAtualizarRequest(
    @NotBlank(message = "O nome não pode ser vazio")
    String nome,

    @Email(message = "E-mail inválido")
    String email,

    @PhoneNumber
    String telefone,

    @Password
    String novaSenha,

    @Password 
    String confirmarNovaSenha,

    @Password 
    @NotBlank(message = "A senha atual é obrigatória")
    String senhaAtual

) {

}
