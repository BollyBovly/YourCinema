package ru.stepan.yourcinema.booking.mapper;

import lombok.experimental.UtilityClass;
import ru.stepan.yourcinema.booking.dto.response.SessionSeatResponse;
import ru.stepan.yourcinema.catalog.facade.SeatInfo;

@UtilityClass
public class SessionSeatMapper {
    public static SessionSeatResponse toDto(SeatInfo seat, boolean available) {
        return new SessionSeatResponse(seat.id(), seat.rowNumber(), seat.seatNumber(), available);
    }
}
