package ru.stepan.yourcinema.catalog.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import ru.stepan.yourcinema.catalog.entity.Session;
import ru.stepan.yourcinema.catalog.entity.SessionStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionRepository extends JpaRepository<Session, UUID> {
    List<Session> findAllByFilm_Id(UUID filmId);

    List<Session> findAllByHall_Id(UUID hallId);

    Optional<Session> findByIdAndFilm_HiddenFalse(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Session> findLockedById(UUID id);

    List<Session> findAllByStatusAndStartTimeAfterAndFilm_HiddenFalseOrderByStartTimeAsc(
            SessionStatus status, Instant startTime
    );

    List<Session> findAllByFilm_IdAndStatusAndStartTimeAfterAndFilm_HiddenFalseOrderByStartTimeAsc(
            UUID filmId, SessionStatus status, Instant startTime
    );
}
