package ru.stepan.yourcinema.catalog.dto.response;

import java.util.UUID;

public record HallResponse(
        UUID id,
        UUID cinemaId,
        String name,
        int rowsCount,
        int seatsPerRow
) {
}
