package ru.stepan.yourcinema.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.stepan.yourcinema.catalog.dto.request.CreateSessionRequest;
import ru.stepan.yourcinema.catalog.dto.response.SessionResponse;
import ru.stepan.yourcinema.catalog.entity.Film;
import ru.stepan.yourcinema.catalog.entity.Hall;
import ru.stepan.yourcinema.catalog.entity.Session;
import ru.stepan.yourcinema.catalog.entity.SessionStatus;
import ru.stepan.yourcinema.catalog.exception.CatalogConflictException;
import ru.stepan.yourcinema.catalog.exception.ResourceNotFoundException;
import ru.stepan.yourcinema.catalog.exception.SessionOverlapException;
import ru.stepan.yourcinema.catalog.mapper.SessionMapper;
import ru.stepan.yourcinema.catalog.repository.FilmRepository;
import ru.stepan.yourcinema.catalog.repository.HallRepository;
import ru.stepan.yourcinema.catalog.repository.SessionRepository;
import ru.stepan.yourcinema.common.persistence.DatabaseConstraints;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SessionService {
    private final SessionRepository sessionRepository;
    private final FilmRepository filmRepository;
    private final HallRepository hallRepository;

    @Transactional
    public SessionResponse create(CreateSessionRequest request) {
        Film film = filmRepository.findById(request.filmId())
                .orElseThrow(() -> new ResourceNotFoundException("Film", request.filmId()));
        if (film.isHidden()) {
            throw new CatalogConflictException("A hidden film cannot be scheduled");
        }
        Hall hall = hallRepository.findById(request.hallId())
                .orElseThrow(() -> new ResourceNotFoundException("Hall", request.hallId()));
        Instant endTime = request.startTime().plus(film.getDurationMinutes(), ChronoUnit.MINUTES);
        Session session = new Session(film, hall, request.startTime(), endTime, request.price());
        try {
            session = sessionRepository.saveAndFlush(session);
        } catch (DataIntegrityViolationException e) {
            if (DatabaseConstraints.isViolationOf(e, "excl_sessions_hall_time")) {
                throw new SessionOverlapException(e);
            }
            throw e;
        }
        return SessionMapper.toDto(session);
    }

    public SessionResponse findById(UUID id) {
        return sessionRepository.findByIdAndFilm_HiddenFalse(id)
                .map(SessionMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Session", id));
    }

    public List<SessionResponse> findAllUpcoming() {
        return sessionRepository.findAllByStatusAndStartTimeAfterAndFilm_HiddenFalseOrderByStartTimeAsc(
                SessionStatus.SCHEDULED, Instant.now()
        ).stream().map(SessionMapper::toDto).toList();
    }

    public List<SessionResponse> findAllUpcomingByFilmId(UUID filmId) {
        return sessionRepository.findAllByFilm_IdAndStatusAndStartTimeAfterAndFilm_HiddenFalseOrderByStartTimeAsc(
                filmId, SessionStatus.SCHEDULED, Instant.now()
        ).stream().map(SessionMapper::toDto).toList();
    }

    @Transactional
    public void cancel(UUID id) {
        Session session = sessionRepository.findLockedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session", id));
        session.cancel();
    }
}
