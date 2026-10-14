package com.tg.avisaai.model.valueobjects;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.tg.avisaai.application.exceptions.DomainException;

import java.util.Objects;

public class Senha {

    private static final String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,}$";
    private final String value; 

   
    private Senha(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainException("A senha não pode ser vazia.");
        }
        this.value = value;
    }

   
    public static Senha create(String rawPassword, PasswordEncoder encoder) {
        if (rawPassword == null || !rawPassword.matches(PASSWORD_PATTERN)) {
            throw new DomainException("A senha não atende aos requisitos mínimos de segurança.");
        }
        return new Senha(encoder.encode(rawPassword));
    }

  
    public static Senha restore(String hash) {
        return new Senha(hash);
    }

   
    public boolean matches(String rawPassword, PasswordEncoder encoder) {
        return encoder.matches(rawPassword, this.value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Senha senha = (Senha) o;
        return Objects.equals(value, senha.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}