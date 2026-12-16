package ru.stepan.yourcinema.user.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = PasswordByteLengthValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface PasswordByteLength {
    String message() default "Password must not 72 bytes in UTF-8";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
