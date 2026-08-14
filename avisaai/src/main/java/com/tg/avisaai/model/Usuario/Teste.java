package com.tg.avisaai.model.Usuario;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;


@Document(collection="Teste")
@Getter
@Setter
public class Teste {

    @Id
    private String id;
    private String category;
    private String name;
    private int quantity;

    public Teste(String id, String name, int quantity, String category){
        super();
        this.id = id; 
        this.name = name;
        this.quantity =quantity;
        this.category = category;
    }
}
