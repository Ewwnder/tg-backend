package com.tg.avisaai.infrastructure.validations.password; 

import com.tg.avisaai.infrastructure.validations.password.Password; 
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordValidator implements ConstraintValidator<Password, String> {

    // Regex usando Lookaheads:
    // - (?=.*[a-z]): Pelo menos 1 letra minúscula
    // - (?=.*[A-Z]): Pelo menos 1 letra maiúscula
    // - (?=.*\d): Pelo menos 1 número
    // - (?=.*[^a-zA-Z0-9]): Pelo menos 1 caractere especial (qualquer símbolo que não seja letra/número)
    // - .{8,}: No mínimo 8 caracteres no total
    private static final String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,}$";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // Delega a obrigatoriedade para @NotNull ou @NotBlank
        }

        return value.matches(PASSWORD_PATTERN);
    }
}