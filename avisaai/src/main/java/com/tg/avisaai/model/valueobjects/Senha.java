package com.tg.avisaai.model.valueobjects;

import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Objects;

public class Senha {

    private static final String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,}$";
    private final String value; // Final para garantir imutabilidade

    // Construtor privado: obriga a criação via factory methods
    private Senha(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("A senha não pode ser vazia.");
        }
        this.value = value;
    }

    // Factory method para validar e criptografar uma nova senha
    public static Senha create(String rawPassword, PasswordEncoder encoder) {
        if (rawPassword == null || !rawPassword.matches(PASSWORD_PATTERN)) {
            throw new IllegalArgumentException("A senha não atende aos requisitos mínimos de segurança.");
        }
        return new Senha(encoder.encode(rawPassword));
    }

    // Factory method para restaurar o hash vindo do banco de dados
    public static Senha restore(String hash) {
        return new Senha(hash);
    }

    // Método utilitário para autenticação/login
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