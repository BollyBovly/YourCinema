package ru.stepan.yourcinema.catalog.mapper;

import lombok.experimental.UtilityClass;
import ru.stepan.yourcinema.catalog.dto.response.HallResponse;
import ru.stepan.yourcinema.catalog.entity.Hall;

@UtilityClass
public class HallMapper {
    public static HallResponse toDto(Hall hall) {
        return new HallResponse(
                hall.getId(),
                hall.getCinema().getId(),
                hall.getName(),
                hall.getRowsCount(),
                hall.getSeatsPerRow()
        );
    }
}
