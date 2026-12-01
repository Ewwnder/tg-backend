package com.tg.avisaai.model.Ocorrencia.historico;


import java.time.Instant;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class HistoricoOcorrencia {

    
    private StatusOcorrencia status;
    private String descricao;
    private String urlFoto;
    private String responsavelId;
    private Instant dataEnvio;

    public HistoricoOcorrencia(){}

    public HistoricoOcorrencia(
        String responsavelId,
        String descricao,
        StatusOcorrencia status,
        String urlFoto

    ){
        this.descricao = descricao;
        this.dataEnvio = Instant.now();
        this.status = status;
        this.responsavelId = responsavelId;
        this.urlFoto = urlFoto;
    }

}

