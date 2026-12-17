package ru.stepan.yourcinema.user.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.stepan.yourcinema.booking.exception.BookingConflictException;
import ru.stepan.yourcinema.booking.exception.BookingNotFoundException;
import ru.stepan.yourcinema.booking.exception.InvalidSeatSelectionException;
import ru.stepan.yourcinema.catalog.exception.CatalogConflictException;
import ru.stepan.yourcinema.catalog.exception.ResourceNotFoundException;
import ru.stepan.yourcinema.user.dto.response.ValidationErrorResponse;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyTaken(EmailAlreadyExistsException e) {
        HttpStatus httpStatus = HttpStatus.CONFLICT;
        ErrorResponse errorResponse = new ErrorResponse(
                httpStatus.value(),
                e.getMessage(),
                Instant.now()
        );
        return ResponseEntity
                .status(httpStatus)
                .body(errorResponse);
    }

    @ExceptionHandler({ResourceNotFoundException.class, BookingNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleResourceNotFound(RuntimeException e) {
        return errorResponse(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler({CatalogConflictException.class, BookingConflictException.class})
    public ResponseEntity<ErrorResponse> handleConflict(RuntimeException e) {
        return errorResponse(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler(InvalidSeatSelectionException.class)
    public ResponseEntity<ErrorResponse> handleInvalidSeatSelection(InvalidSeatSelectionException e) {
        return errorResponse(HttpStatus.BAD_REQUEST, e);
    }

    private ResponseEntity<ErrorResponse> errorResponse(HttpStatus status, RuntimeException e) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), e.getMessage(), Instant.now()));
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
                        Instant.now(),
                        errors
                );
        return ResponseEntity.badRequest().body(errorResponse);
    }
}
