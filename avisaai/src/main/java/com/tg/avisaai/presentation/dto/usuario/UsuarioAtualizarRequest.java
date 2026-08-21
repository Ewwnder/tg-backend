package com.tg.avisaai.presentation.dto.usuario;

import org.hibernate.validator.constraints.br.CPF;

import com.tg.avisaai.infrastructure.validations.password.Password;
import com.tg.avisaai.infrastructure.validations.phone.PhoneNumber;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record UsuarioAtualizarRequest(
            
    @NotNull(message = "O nome do usuário não pode ser nulo ou vazio")
    String nome,
    
    @NotNull(message = "O e-mail não pode ser nulo ou vazio")
    @Email(message = "O e-mail deve seguir o padrão, email@example.com")
    String email,

    @NotNull
    @PhoneNumber(message = "O telefone deve ser válido")
    String telefone


) {

}
