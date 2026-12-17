package ru.stepan.yourcinema.catalog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.stepan.yourcinema.catalog.dto.request.CreateHallRequest;
import ru.stepan.yourcinema.catalog.dto.response.HallResponse;
import ru.stepan.yourcinema.catalog.service.HallService;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class HallController {
    private final HallService hallService;

    @PostMapping("/admin/halls")
    @ResponseStatus(HttpStatus.CREATED)
    public HallResponse create(@Valid @RequestBody CreateHallRequest request) {
        return hallService.create(request);
    }

    @GetMapping("/cinemas/{cinemaId}/halls")
    public List<HallResponse> findAllByCinemaId(@PathVariable UUID cinemaId) {
        return hallService.findAllByCinemaId(cinemaId);
    }

    @GetMapping("/halls/{id}")
    public HallResponse findById(@PathVariable UUID id) {
        return hallService.findById(id);
    }
}
