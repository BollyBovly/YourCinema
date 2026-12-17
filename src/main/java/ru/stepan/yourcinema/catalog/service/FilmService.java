package ru.stepan.yourcinema.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.stepan.yourcinema.catalog.dto.request.CreateFilmRequest;
import ru.stepan.yourcinema.catalog.dto.response.FilmResponse;
import ru.stepan.yourcinema.catalog.entity.Film;
import ru.stepan.yourcinema.catalog.exception.ResourceNotFoundException;
import ru.stepan.yourcinema.catalog.mapper.FilmMapper;
import ru.stepan.yourcinema.catalog.repository.FilmRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FilmService {
    private final FilmRepository filmRepository;

    @Transactional
    public FilmResponse create(CreateFilmRequest request) {
        Film film = new Film(request.title(), request.description(), request.durationMinutes(), null);
        return FilmMapper.toDto(filmRepository.save(film));
    }

    public List<FilmResponse> findAllVisible() {
        return filmRepository.findAllByHiddenFalse().stream().map(FilmMapper::toDto).toList();
    }

    public FilmResponse findById(UUID id) {
        return filmRepository.findById(id)
                .filter(film -> !film.isHidden())
                .map(FilmMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Film", id));
    }

    @Transactional
    public void hide(UUID id) {
        getFilm(id).setHidden(true);
    }

    @Transactional
    public void unhide(UUID id) {
        getFilm(id).setHidden(false);
    }

    private Film getFilm(UUID id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Film", id));
    }
}
