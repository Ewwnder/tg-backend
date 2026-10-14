package com.tg.avisaai.model.valueobjects;

import java.util.Objects;

import com.tg.avisaai.application.exceptions.DomainException;

public class CPF {

    private final String value;

    public CPF(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainException("CPF não pode ser nulo ou vazio.");
        }

        String digitsOnly = value.replaceAll("\\D", "");

        if (!isValidCpf(digitsOnly)) {
            throw new DomainException("CPF inválido: " + value);
        }

        this.value = digitsOnly;
    }

    private static boolean isValidCpf(String cpf) {
        if (cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        try {
            int sum = 0;
            for (int i = 0; i < 9; i++) {
                sum += (cpf.charAt(i) - '0') * (10 - i);
            }
            int firstDigit = 11 - (sum % 11);
            if (firstDigit >= 10) firstDigit = 0;

            if (firstDigit != (cpf.charAt(9) - '0')) return false;

            sum = 0;
            for (int i = 0; i < 10; i++) {
                sum += (cpf.charAt(i) - '0') * (11 - i);
            }
            int secondDigit = 11 - (sum % 11);
            if (secondDigit >= 10) secondDigit = 0;

            return secondDigit == (cpf.charAt(10) - '0');
        } catch (Exception e) {
            return false;
        }
    }

    public String getValue() {
        return value;
    }

    public String formatted() {
        return value.replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CPF cpf = (CPF) o;
        return Objects.equals(value, cpf.value);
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