package com.tg.avisaai.infrastructure.validations.phone;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneValidator implements ConstraintValidator<PhoneNumber, String> {

    // Regex para validar apenas os dígitos:
    // - (?:55)?: DDI 55 opcional
    // - ([1-9]{2}): DDD de 11 a 99
    // - (?:9[1-9]\d{7}|[2-5]\d{7}): Celular (9 + 8 dígitos) OU Fixo (8 dígitos começando de 2 a 5)
    private static final String PHONE_PATTERN = "^(?:55)?([1-9]{2})(?:9[1-9]\\d{7}|[2-5]\\d{7})$";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // Delega a validação de campo obrigatório para @NotNull ou @NotBlank
        }

        // Remove parênteses, traços, espaços e sinal de + antes de validar os dígitos
        String numbersOnly = value.replaceAll("\\D", "");
        return numbersOnly.matches(PHONE_PATTERN);
    }
}