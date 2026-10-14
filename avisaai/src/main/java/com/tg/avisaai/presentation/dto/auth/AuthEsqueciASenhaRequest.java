package com.tg.avisaai.presentation.dto.auth;

import org.hibernate.validator.constraints.br.CPF;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema (description = "DTO de requisição para endpoint de esqueci a senha")
public record AuthEsqueciASenhaRequest(

    @Schema (description = "Informar o CPF com formatação", example = "XXX.XXX.XXX-XX")
    @CPF 
    @NotNull 
    String cpf

) {

}
