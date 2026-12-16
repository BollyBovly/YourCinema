package ru.stepan.yourcinema.catalog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateFilmRequest(
        @NotBlank
        @Size(max = 255)
        String title,
        String description,
        @NotNull
        @Positive
        Integer durationMinutes
) {
}
