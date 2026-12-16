package ru.stepan.yourcinema.user.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ValidationErrorResponse(
        int status,
        String message,
        Instant timestamp,
        Map<String, List<String>> errors
) {
}
