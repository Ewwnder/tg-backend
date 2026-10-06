package com.tg.avisaai.presentation.dto.ocorrencia;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.valueobjects.Localizacao;



public record OcorrenciaResumidaResponse( 
    String codigoString,
    String categoriaNome,
    Localizacao localizacao,
    StatusOcorrencia statusOcorrencia
) {

}
