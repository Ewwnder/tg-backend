package com.tg.avisaai.presentation.dto.ocorrencia;

import jakarta.validation.constraints.NotBlank;

public record OcorrenciaAvaliacaoRequest(

    @NotBlank 
    String ocorrenciaId,

    @NotBlank 
    String tipoAvaliacao

) {

}
