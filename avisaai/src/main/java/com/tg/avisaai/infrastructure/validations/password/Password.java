package com.tg.avisaai.infrastructure.validations.password;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = PasswordValidator.class) 
@Target({ ElementType.FIELD }) 
@Retention(RetentionPolicy.RUNTIME) 
public @interface Password {
    String message ()  default  "A senha deve ter no mínimo 8 caracteres, contendo 1 letra minúscula, 1 letra maiúscula, 1 número e 1 caracter especial" ; 
    Class<?>[] groups() default {}; 
    Class<? extends  Payload >[] payload() default {}; 

}
