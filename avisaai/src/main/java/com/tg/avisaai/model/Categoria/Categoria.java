package com.tg.avisaai.model.Categoria;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document(collection = "categorias")
@Getter
@Setter
public class Categoria {
    @Id
    String id;
    String nome;
    String descricao;

    boolean ativa;
    LocalDateTime dataCadastro;
    LocalDateTime dataUltimaAtualizacao;

    public Categoria(){}

    public Categoria(String nome, String descricao){
        this.nome = nome;
        this.descricao = descricao;
        this.ativa = true;
        this.dataCadastro = LocalDateTime.now();
        this.dataUltimaAtualizacao = LocalDateTime.now();
    }

    public void ativar(){
        this.ativa = true;
    }

    public void inativar(){
        this.ativa = false;
    }


}
