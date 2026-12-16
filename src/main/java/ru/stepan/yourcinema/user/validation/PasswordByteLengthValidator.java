package ru.stepan.yourcinema.user.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.nio.charset.StandardCharsets;

public class PasswordByteLengthValidator implements ConstraintValidator<PasswordByteLength, String> {
    private final static int BCRYTBYTESLENGTH = 72;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || value.getBytes(StandardCharsets.UTF_8).length <= BCRYTBYTESLENGTH;
    }
}
