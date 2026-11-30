package com.tg.avisaai.presentation.dto.ocorrencia;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;


public record OcorrenciaProximasSugestaoResponse(

    String id,

    String categoriaNome,

    String descricao,

    String enderecoCompleto,

    String distancia,

    StatusOcorrencia status


) {

}
