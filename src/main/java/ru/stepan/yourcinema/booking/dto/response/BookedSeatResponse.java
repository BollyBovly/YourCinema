package ru.stepan.yourcinema.booking.dto.response;

import java.util.UUID;

public record BookedSeatResponse(
        UUID seatId,
        int rowNumber,
        int seatNumber
) {
}
