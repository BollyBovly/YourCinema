package ru.stepan.yourcinema.catalog.dto.response;

import java.util.UUID;

public record CinemaResponse(
        UUID id,
        String name,
        String address
) {
}
