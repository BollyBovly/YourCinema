package ru.stepan.yourcinema.catalog.dto.response;

import ru.stepan.yourcinema.catalog.entity.SessionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SessionResponse(
        UUID id,
        UUID filmId,
        UUID hallId,
        Instant startTime,
        Instant endTime,
        BigDecimal price,
        SessionStatus status
) {
}
