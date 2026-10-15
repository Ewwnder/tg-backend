package com.tg.avisaai.infrastructure.security.security_entities;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document 
@Getter 
@Setter 
public class RedefinirSenhaToken {

    @Id 
    private String id;

    @Indexed (unique = true)
    private String usuarioId;

    @Indexed (unique = true)
    private String token;

    @Indexed (expireAfter = "0s")
    private Instant dataExpiracao;


    public RedefinirSenhaToken(){}

    public RedefinirSenhaToken(String usuarioId, Instant dataExpiracao){
        this.usuarioId = usuarioId;
        this.token = UUID.randomUUID().toString();
        this.dataExpiracao = dataExpiracao;

    }
}
