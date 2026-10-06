package com.tg.avisaai.presentation.dto.ocorrencia;

import java.time.LocalDateTime;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.valueobjects.Localizacao;

public record ListagemOcorrenciasResponse(  
    String codigoOcorrencia,
    String categoriaNome,
    LocalDateTime dataOcorrencia,
    String nomeRua
    ) {

}
