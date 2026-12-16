package ru.stepan.yourcinema.catalog.dto.response;

import java.util.UUID;

public record FilmResponse(
        UUID id,
        String title,
        String description,
        int durationMinutes,
        String coverKey,
        boolean hidden
) {
}
