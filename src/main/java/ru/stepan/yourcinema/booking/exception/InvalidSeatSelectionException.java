package ru.stepan.yourcinema.booking.exception;

public class InvalidSeatSelectionException extends RuntimeException {
    public InvalidSeatSelectionException(String message) {
        super(message);
    }
}
