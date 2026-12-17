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
import ru.stepan.yourcinema.catalog.dto.request.CreateSessionRequest;
import ru.stepan.yourcinema.catalog.dto.response.SessionResponse;
import ru.stepan.yourcinema.catalog.service.SessionService;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class SessionController {
    private final SessionService sessionService;

    @PostMapping("/admin/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse create(@Valid @RequestBody CreateSessionRequest request) {
        return sessionService.create(request);
    }

    @GetMapping("/sessions")
    public List<SessionResponse> findAllUpcoming() {
        return sessionService.findAllUpcoming();
    }

    @GetMapping("/films/{filmId}/sessions")
    public List<SessionResponse> findAllUpcomingByFilmId(@PathVariable UUID filmId) {
        return sessionService.findAllUpcomingByFilmId(filmId);
    }

    @GetMapping("/sessions/{id}")
    public SessionResponse findById(@PathVariable UUID id) {
        return sessionService.findById(id);
    }

    @PatchMapping("/admin/sessions/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable UUID id) {
        sessionService.cancel(id);
    }
}
