package ru.stepan.yourcinema.catalog.facade;

import java.util.UUID;

public record SeatInfo(
        UUID id,
        UUID hallId,
        int rowNumber,
        int seatNumber
) {
}
