package com.tg.avisaai.presentation.dto.ocorrencia;

import java.time.Instant;
import java.time.LocalDateTime;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.valueobjects.Localizacao;

public record OcorrenciaListagemResponse(  
    String codigoOcorrencia,
    String categoriaNome,
    String status,
    Instant dataOcorrencia,
    String nomeRua
    ) {

}
