package com.tg.avisaai.presentation.dto.auth;

import org.hibernate.validator.constraints.br.CPF;

import jakarta.validation.constraints.NotNull;

public record AuthEsqueciASenhaRequest(

    @CPF 
    @NotNull 
    String cpf

) {

}
