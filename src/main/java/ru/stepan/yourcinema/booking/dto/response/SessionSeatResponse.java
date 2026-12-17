package ru.stepan.yourcinema.booking.dto.response;

import java.util.UUID;

public record SessionSeatResponse(
        UUID seatId,
        int rowNumber,
        int seatNumber,
        boolean available
) {
}
