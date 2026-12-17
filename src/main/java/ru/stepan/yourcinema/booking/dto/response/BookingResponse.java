package ru.stepan.yourcinema.booking.dto.response;

import ru.stepan.yourcinema.booking.entity.BookingStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        UUID userId,
        UUID sessionId,
        BookingStatus status,
        Instant createdAt,
        Instant expiresAt,
        List<BookedSeatResponse> seats
) {
}
