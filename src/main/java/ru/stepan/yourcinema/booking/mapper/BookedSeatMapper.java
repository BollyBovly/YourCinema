package ru.stepan.yourcinema.booking.mapper;

import lombok.experimental.UtilityClass;
import ru.stepan.yourcinema.booking.dto.response.BookedSeatResponse;
import ru.stepan.yourcinema.catalog.facade.SeatInfo;

@UtilityClass
public class BookedSeatMapper {
    public static BookedSeatResponse toDto(SeatInfo seat) {
        return new BookedSeatResponse(seat.id(), seat.rowNumber(), seat.seatNumber());
    }
}
