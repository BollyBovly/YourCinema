package ru.stepan.yourcinema.catalog.mapper;

import lombok.experimental.UtilityClass;
import ru.stepan.yourcinema.catalog.dto.response.FilmResponse;
import ru.stepan.yourcinema.catalog.entity.Film;

@UtilityClass
public class FilmMapper {
    public static FilmResponse toDto(Film film) {
        return new FilmResponse(
                film.getId(),
                film.getTitle(),
                film.getDescription(),
                film.getDurationMinutes(),
                film.getCoverKey(),
                film.isHidden()
        );
    }
}
