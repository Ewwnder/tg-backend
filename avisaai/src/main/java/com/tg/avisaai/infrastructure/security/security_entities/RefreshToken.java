package com.tg.avisaai.infrastructure.security.security_entities;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document 
@Getter 
@Setter 
public class RefreshToken {

    @Id 
    private String id;

    @Indexed (unique = true)
    private String usuarioId;

    @Indexed (unique = true)
    private String token;

    @Indexed (expireAfter = "0s")
    private Instant dataExpiracao;

    public RefreshToken(){}

    public RefreshToken(String usuarioId, String token, Instant dataExpiracao){
        this.usuarioId = usuarioId;
        this.token = token;
        this.dataExpiracao = dataExpiracao;
    }
}
