package ru.stepan.yourcinema.catalog.dto.response;

import java.util.UUID;

public record SeatResponse(
        UUID id,
        UUID hallId,
        int rowNumber,
        int seatNumber
) {
}
