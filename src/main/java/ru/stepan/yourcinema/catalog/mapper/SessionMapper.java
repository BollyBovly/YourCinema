package ru.stepan.yourcinema.catalog.mapper;

import lombok.experimental.UtilityClass;
import ru.stepan.yourcinema.catalog.dto.response.SessionResponse;
import ru.stepan.yourcinema.catalog.entity.Session;

@UtilityClass
public class SessionMapper {
    public static SessionResponse toDto(Session session) {
        return new SessionResponse(
                session.getId(),
                session.getFilm().getId(),
                session.getHall().getId(),
                session.getStartTime(),
                session.getEndTime(),
                session.getPrice(),
                session.getStatus()
        );
    }
}
