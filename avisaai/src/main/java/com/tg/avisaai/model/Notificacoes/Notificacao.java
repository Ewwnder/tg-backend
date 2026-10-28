package com.tg.avisaai.model.Notificacoes;

import java.time.Instant;
import java.time.LocalDateTime;

import org.springframework.cglib.core.Local;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document 
@Getter 
@Setter 
@CompoundIndexes({
    @CompoundIndex(name = "usuario_lida_data", def = "{'usuarioId': 1, 'lida': 1, 'dataNotificacao': -1}"),
    @CompoundIndex(name = "notificacao_unica_evento", def = "{'usuarioId': 1, 'ocorrenciaId': 1, 'tipoAlteracao': 1}", unique = true)
})
public class Notificacao {


    @Id 
    private String id;

    private String usuarioId;

    private String ocorrenciaId;


    private String tipoNotificacao; // CRIADA, MODIFICADA, EXCLUIDA
    private String tipoStatus;      // PENDENTE, EM_ANDAMENTO, CONCLUIDA, ARQUIVADA

    private String mensagem;

    private boolean lida = false;

    @Indexed (expireAfter = "30d")
    private Instant dataNotificacao;

    public Notificacao(){}
    public Notificacao(String usuarioId, String ocorrenciaId, String tipoNotificacao, String tipoStatus, String mensagem){
        this.usuarioId = usuarioId;
        this.ocorrenciaId = ocorrenciaId;
        this.tipoNotificacao = tipoNotificacao;
        this.tipoStatus = tipoStatus;
        this.mensagem = mensagem;
        this.dataNotificacao = Instant.now();
        this.lida = false; 
    }

    public void marcarComoLida(){
        this.lida = true;
    }
}
