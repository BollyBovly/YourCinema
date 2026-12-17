package ru.stepan.yourcinema.catalog.facade;

import ru.stepan.yourcinema.catalog.entity.SessionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SessionInfo(
        UUID id,
        UUID hallId,
        Instant startTime,
        BigDecimal price,
        SessionStatus status,
        boolean filmHidden
) {
}
