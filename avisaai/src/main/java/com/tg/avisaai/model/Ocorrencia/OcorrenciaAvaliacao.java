package com.tg.avisaai.model.Ocorrencia;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document 
@Getter 
@Setter 
public class OcorrenciaAvaliacao {

    @Id 
    private String id;

    private String codOcorrencia;
    private String codUsuario;
    private TipoAvaliacao tipoAvaliacao;
}
