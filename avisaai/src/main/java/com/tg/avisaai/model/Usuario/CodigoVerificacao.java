package com.tg.avisaai.model.Usuario;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Document(collection = "codigos_verificacao")
@CompoundIndex(name = "email_data_idx", def = "{'email': 1, 'dataCriacao': -1}")
public class CodigoVerificacao {

    @Id
    private String id;


    private String email;

    private String codigo;

    // O MongoDB apaga este documento automaticamente após 900 segundos (15 minutos)
    @Indexed(expireAfter = "15m")
    private Instant dataCriacao = Instant.now();

    public CodigoVerificacao(){
        
    }

    public CodigoVerificacao(String email, String codigo) {
        this.email = email;
        this.codigo = codigo;
        this.dataCriacao = Instant.now();
    }

    // Getters e Setters
}