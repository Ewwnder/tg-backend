package com.tg.avisaai.presentation.dto.usuario;

import org.hibernate.validator.constraints.br.CPF;

import com.tg.avisaai.infrastructure.validations.password.Password;
import com.tg.avisaai.infrastructure.validations.phone.PhoneNumber;

import jakarta.validation.constraints.Email;

import jakarta.validation.constraints.NotNull;

public record UsuarioCadastroRequest(
           
    @NotNull
    String nome,
    
    @NotNull
    @Email
    String email,

    @NotNull
    @PhoneNumber
    String telefone,

    @NotNull
    @CPF
    String cpf,

    @NotNull
    @Password
    String senha
){

}