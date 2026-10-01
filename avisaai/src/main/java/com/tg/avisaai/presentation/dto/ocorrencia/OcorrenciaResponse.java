package com.tg.avisaai.presentation.dto.ocorrencia;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.valueobjects.Localizacao;



public record OcorrenciaResponse( 
    

    String categoriaNome,
    String descricao,
    LocalDateTime dataOcorrencia,
    String urlFoto,
    Localizacao localizacao,
    Long avaliacoesPositivas,
    Long avaliacoesNegativas,
    StatusOcorrencia statusOcorrencia
) {

}
