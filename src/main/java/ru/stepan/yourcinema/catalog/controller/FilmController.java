package ru.stepan.yourcinema.catalog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.stepan.yourcinema.catalog.dto.request.CreateFilmRequest;
import ru.stepan.yourcinema.catalog.dto.response.FilmResponse;
import ru.stepan.yourcinema.catalog.service.FilmService;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class FilmController {
    private final FilmService filmService;

    @PostMapping("/admin/films")
    @ResponseStatus(HttpStatus.CREATED)
    public FilmResponse create(@Valid @RequestBody CreateFilmRequest request) {
        return filmService.create(request);
    }

    @GetMapping("/films")
    public List<FilmResponse> findAllVisible() {
        return filmService.findAllVisible();
    }

    @GetMapping("/films/{id}")
    public FilmResponse findById(@PathVariable UUID id) {
        return filmService.findById(id);
    }

    @PatchMapping("/admin/films/{id}/hide")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hide(@PathVariable UUID id) {
        filmService.hide(id);
    }

    @PatchMapping("/admin/films/{id}/unhide")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unhide(@PathVariable UUID id) {
        filmService.unhide(id);
    }
}
