package ru.stepan.yourcinema.catalog.mapper;

import lombok.experimental.UtilityClass;
import ru.stepan.yourcinema.catalog.dto.response.CinemaResponse;
import ru.stepan.yourcinema.catalog.entity.Cinema;

@UtilityClass
public class CinemaMapper {
    public static CinemaResponse toDto(Cinema cinema) {
        return new CinemaResponse(
                cinema.getId(),
                cinema.getName(),
                cinema.getAddress()
        );
    }
}
