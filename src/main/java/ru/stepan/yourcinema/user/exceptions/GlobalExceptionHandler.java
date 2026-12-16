package ru.stepan.yourcinema.user.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.stepan.yourcinema.user.dto.response.ValidationErrorResponse;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    Instant timestamp = Instant.now();
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyTaken(EmailAlreadyExistsException e) {
        HttpStatus httpStatus = HttpStatus.CONFLICT;
        ErrorResponse errorResponse = new ErrorResponse(
                httpStatus.value(),
                e.getMessage(),
                timestamp
        );
        return ResponseEntity
                .status(httpStatus)
                .body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> validationError(MethodArgumentNotValidException e) {
        Map<String, List<String>> errors = new HashMap<>();
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        e.getBindingResult().getFieldErrors().forEach(error ->
                errors.computeIfAbsent(
                        error.getField(),
                        key -> new ArrayList<>()
                ).add(error.getDefaultMessage()));
        ValidationErrorResponse errorResponse =
                new ValidationErrorResponse(
                        httpStatus.value(),
                        "Validation failed",
                        timestamp,
                        errors
                );
        return ResponseEntity.badRequest().body(errorResponse);
    }
}
