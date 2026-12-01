package com.tg.avisaai.model.Ocorrencia.avaliacao;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document
@CompoundIndexes({
    @CompoundIndex(
        name = "idx_ocorrencia_usuario_unico", 
        def = "{'codOcorrencia': 1, 'codUsuario': 1}", 
        unique = true
    )
}) 
@Getter 
@Setter 
public class OcorrenciaAvaliacao {

    @Id 
    private String id;

    private String codOcorrencia;
    private String codUsuario;
    private TipoAvaliacao tipoAvaliacao;

    public OcorrenciaAvaliacao(){}

    public OcorrenciaAvaliacao(String codOcorrencia, String codUsuario, TipoAvaliacao tipoAvaliacao){
        this.codOcorrencia =codOcorrencia;
        this.codUsuario = codUsuario;
        this.tipoAvaliacao = tipoAvaliacao;
    }
}
