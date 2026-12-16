package ru.stepan.yourcinema.catalog.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CreateSessionRequest(
        @NotNull
        UUID filmId,
        @NotNull
        UUID hallId,
        @NotNull
        @Future
        Instant startTime,
        @NotNull
        @Positive
        @Digits(integer = 8, fraction = 2)
        BigDecimal price
) {
}
