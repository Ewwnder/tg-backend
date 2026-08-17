package com.tg.avisaai.model.Usuario;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.tg.avisaai.model.valueobjects.CPF;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.model.valueobjects.Senha;
import com.tg.avisaai.model.valueobjects.Telefone;

import lombok.Getter;
import lombok.Setter;

@Document(collection = "usuarios")
@Getter
@Setter
public class Usuario {
    @Id
    private String id;
    private String nome;
    private Email email;
    private Senha senha;
    private CPF cpf;
    private Telefone telefone;
    private LocalDateTime criadoEm;
    private LocalDateTime ultimaAtualizacao;
    private boolean verificado;

    public Usuario(){

    }

    public Usuario(String nome, String email, String telefone, String cpf, Senha senha){
        this.nome = nome;
        this.email = new Email(email);
        this.telefone = new Telefone(telefone);
        this.cpf = new CPF(cpf);
        this.criadoEm = LocalDateTime.now();
        this.ultimaAtualizacao = LocalDateTime.now();
        this.verificado=false;
        this.senha = senha;
    }

    public void verificar(){
        this.verificado = true;
        return;
    }

    public void alterarSenha(String novaSenha, PasswordEncoder passwordEncoder){
        this.senha = Senha.create(novaSenha, passwordEncoder);
    }
}
