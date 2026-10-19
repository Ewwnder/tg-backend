package com.tg.avisaai.presentation.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ValidarCodigoReenvioRequest(

    @Email 
    @NotBlank 
    String email

) {

}
