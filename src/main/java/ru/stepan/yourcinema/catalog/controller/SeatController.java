package ru.stepan.yourcinema.catalog.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.stepan.yourcinema.catalog.dto.response.SeatResponse;
import ru.stepan.yourcinema.catalog.service.SeatService;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class SeatController {
    private final SeatService seatService;

    @GetMapping("/halls/{hallId}/seats")
    public List<SeatResponse> findAllByHallId(@PathVariable UUID hallId) {
        return seatService.findAllByHallId(hallId);
    }
}
