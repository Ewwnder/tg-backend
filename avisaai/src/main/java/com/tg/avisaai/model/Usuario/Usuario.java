package com.tg.avisaai.model.Usuario;

import java.time.Instant;
import java.time.LocalDateTime;


import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.model.valueobjects.CPF;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.model.valueobjects.Senha;
import com.tg.avisaai.model.valueobjects.Telefone;

import lombok.Getter;
import lombok.Setter;



@Document(collection = "usuarios")
@CompoundIndexes({
    @CompoundIndex(name = "email_unico_idx", def = "{'email.value': 1}", unique = true),
    @CompoundIndex(name = "cpf_unico_idx", def = "{'cpf.value': 1}", unique = true)
})
@Getter
@Setter
public class Usuario {
    @Id
    private String id;
    private String nome;

    private Email email;
    private Email emailProvisorio;
    private Senha senha;
    private CPF cpf;
    private Telefone telefone;
    private Instant criadoEm;
    private Instant ultimaAtualizacao;
    private boolean verificado;
    private Role role;

    public Usuario(){

    }

    public Usuario(String nome, String email, String emailProvisorio, String telefone, String cpf, Senha senha){
        this.nome = nome;
        this.email = new Email(email);
        this.emailProvisorio = null;
        this.telefone = new Telefone(telefone);
        this.cpf = new CPF(cpf);
        this.criadoEm = Instant.now();
        this.ultimaAtualizacao = Instant.now();
        this.verificado=false;
        this.senha = senha;
        this.role = Role.USER;
    }

    public void verificar(){
        this.verificado = true;
        return;
    }

    public boolean ehVerificado(){
        return this.verificado;
    }

    public void alterarSenha(String novaSenha, PasswordEncoder passwordEncoder){
        this.senha = Senha.create(novaSenha, passwordEncoder);
    }

    public void promoverAdmin(){
        if(!this.verificado){
            throw new DomainException("Usuário não pode ser promovido pois ainda não é verificado");
        }
        this.role = Role.ADMIN;
    }
}
