package ru.stepan.yourcinema.catalog.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateHallRequest(
        @NotNull
        UUID cinemaId,
        @NotBlank
        @Size(max = 255)
        String name,
        @NotNull
        @Positive
        @Max(30)
        Integer rowsCount,
        @NotNull
        @Positive
        @Max(40)
        Integer seatsPerRow
) {
}
