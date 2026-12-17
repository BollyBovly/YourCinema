package ru.stepan.yourcinema.catalog.mapper;

import lombok.experimental.UtilityClass;
import ru.stepan.yourcinema.catalog.dto.response.SeatResponse;
import ru.stepan.yourcinema.catalog.entity.Seat;

@UtilityClass
public class SeatMapper {
    public static SeatResponse toDto(Seat seat) {
        return new SeatResponse(
                seat.getId(),
                seat.getHall().getId(),
                seat.getRowNumber(),
                seat.getSeatNumber()
        );
    }
}
