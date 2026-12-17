package ru.stepan.yourcinema.booking.mapper;

import lombok.experimental.UtilityClass;
import ru.stepan.yourcinema.booking.dto.response.BookedSeatResponse;
import ru.stepan.yourcinema.booking.dto.response.BookingResponse;
import ru.stepan.yourcinema.booking.entity.Booking;

import java.util.List;

@UtilityClass
public class BookingMapper {
    public static BookingResponse toDto(Booking booking, List<BookedSeatResponse> seats) {
        return new BookingResponse(
                booking.getId(),
                booking.getUserId(),
                booking.getSessionId(),
                booking.getStatus(),
                booking.getCreatedAt(),
                booking.getExpiresAt(),
                seats
        );
    }
}
