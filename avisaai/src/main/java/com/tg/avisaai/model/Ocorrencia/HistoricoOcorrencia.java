package com.tg.avisaai.model.Ocorrencia;


import java.time.Instant;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document 
@Getter 
@Setter 
public class HistoricoOcorrencia {

    @Id 
    private String id;
    private String codOcorrencia;
    private Instant dataModificacao;
    private String idAdminResponsavel;
    private String descricaoModificacao;
    private StatusOcorrencia statusAnterior;
    private StatusOcorrencia statusNovo;

    public HistoricoOcorrencia(){}

    public HistoricoOcorrencia(
        String codOcorrencia, 
        String idAdminResponsavel,
        String descricaoModificacao,
        StatusOcorrencia statusAnterior,
        StatusOcorrencia statusNovo


    ){
        this.codOcorrencia = codOcorrencia;
        this.dataModificacao = Instant.now();
        this.idAdminResponsavel = idAdminResponsavel;
        this.descricaoModificacao = descricaoModificacao;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
    }

}

