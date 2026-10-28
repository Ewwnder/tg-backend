package com.tg.avisaai.presentation.dto.usuario;

import org.hibernate.validator.constraints.br.CPF;

import com.tg.avisaai.infrastructure.validations.phone.PhoneNumber;

import jakarta.validation.constraints.Email;

public record UsuarioPerfilResponse(
    String id,
    String nome,
    String email,
    String telefone,
    String cpf


) {

}
