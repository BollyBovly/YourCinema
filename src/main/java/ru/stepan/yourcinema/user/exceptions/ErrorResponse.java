package ru.stepan.yourcinema.user.exceptions;

import org.springframework.http.HttpStatus;

import java.time.Instant;

public record ErrorResponse(
        int status,
        String message,
        Instant timeInstant
) {
}
