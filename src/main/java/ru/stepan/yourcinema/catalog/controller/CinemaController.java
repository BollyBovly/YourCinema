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
import ru.stepan.yourcinema.catalog.dto.request.CreateCinemaRequest;
import ru.stepan.yourcinema.catalog.dto.response.CinemaResponse;
import ru.stepan.yourcinema.catalog.service.CinemaService;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class CinemaController {
    private final CinemaService cinemaService;

    @PostMapping("/admin/cinemas")
    @ResponseStatus(HttpStatus.CREATED)
    public CinemaResponse create(@Valid @RequestBody CreateCinemaRequest request) {
        return cinemaService.create(request);
    }

    @GetMapping("/cinemas")
    public List<CinemaResponse> findAll() {
        return cinemaService.findAll();
    }

    @GetMapping("/cinemas/{id}")
    public CinemaResponse findById(@PathVariable UUID id) {
        return cinemaService.findById(id);
    }
}
