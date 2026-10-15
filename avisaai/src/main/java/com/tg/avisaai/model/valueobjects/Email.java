package com.tg.avisaai.model.valueobjects;

import java.util.Objects;

import com.tg.avisaai.application.exceptions.DomainException;

public class Email {

    private static final String EMAIL_PATTERN = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    
    private final String value; // Tornar final para garantir imutabilidade

    public Email(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainException("E-mail não pode ser nulo ou vazio.");
        }

        String normalized = value.trim().toLowerCase();

        if (!normalized.matches(EMAIL_PATTERN)) {
            throw new DomainException("E-mail inválido: " + value + " siga o exemplo: example@example.com");
        }

        this.value = normalized;
    }

    public String getValue() {
        return value;
    }

    public String getUsername() {
        return value.split("@")[0];
    }

    public String getDomain() {
        return value.split("@")[1];
    }

    // Value Objects DEVEM comparar igualdade pelo valor contido
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Email email = (Email) o;
        return Objects.equals(value, email.value);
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