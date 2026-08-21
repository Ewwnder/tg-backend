package com.tg.avisaai.presentation.dto.usuario;

import org.hibernate.validator.constraints.br.CPF;

import com.tg.avisaai.infrastructure.validations.password.Password;
import com.tg.avisaai.infrastructure.validations.phone.PhoneNumber;

import jakarta.validation.constraints.Email;

import jakarta.validation.constraints.NotNull;

public record UsuarioCadastroRequest(
           
    @NotNull(message = "O nome do usuário não pode ser nulo")
    String nome,
    
    @NotNull(message = "O email do usuário não pode ser nulo")
    @Email
    String email,

    @NotNull(message = "O telefone do usuário não pode ser nulo")
    @PhoneNumber
    String telefone,

    @NotNull(message = "O cpf do usuário não pode ser nulo")
    @CPF(message = "O CPF deve vir no formato padrão brasileiro XXX.XXX.XXX-XX")
    String cpf,

    @NotNull(message = "A senha não pode ser nula")
    @Password
    String senha
){

}