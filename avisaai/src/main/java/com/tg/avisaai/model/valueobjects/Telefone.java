package com.tg.avisaai.model.valueobjects;

import java.util.Objects;

import com.tg.avisaai.application.exceptions.DomainException;

public class Telefone {

    private static final String PHONE_PATTERN = "^(?:55)?([1-9]{2})(?:9[1-9]\\d{7}|[2-5]\\d{7})$";
    private final String value;

    public Telefone(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainException("Telefone não pode ser nulo ou vazio.");
        }

        String digitsOnly = value.replaceAll("\\D", "");

        if (!digitsOnly.matches(PHONE_PATTERN)) {
            throw new DomainException("Telefone inválido: " + value + " siga os padrões: (XX) XXXXX-XXXX ou (XX) XXXX-XXXX");
        }

        this.value = digitsOnly;
    }

    public String getValue() {
        return value;
    }

    public String formatted() {
        String number = (value.startsWith("55") && value.length() > 11) ? value.substring(2) : value;
        
        if (number.length() == 11) {
            return number.replaceFirst("(\\d{2})(\\d{5})(\\d{4})", "($1) $2-$3");
        }
        if (number.length() == 10) {
            return number.replaceFirst("(\\d{2})(\\d{4})(\\d{4})", "($1) $2-$3");
        }
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Telefone telefone = (Telefone) o;
        return Objects.equals(value, telefone.value);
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