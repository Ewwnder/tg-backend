package com.tg.avisaai.model.Notificacoes;

import java.time.Instant;
import java.time.LocalDateTime;

import org.springframework.cglib.core.Local;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document 
@Getter 
@Setter 
public class Notificacao {


    @Id 
    private String id;

    private String usuarioId;

    private String ocorrenciaId;

    private String tipoAlteracao;

    private String mensagem;

    private boolean lida;

    private Instant dataNotificacao;

}
