package ru.stepan.yourcinema.booking.exception;

public class SeatAlreadyBookedException extends BookingConflictException {
    public SeatAlreadyBookedException(Throwable cause) {
        super("One or more selected seats are already booked", cause);
    }
}
