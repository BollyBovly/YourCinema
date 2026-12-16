package ru.stepan.yourcinema.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.stepan.yourcinema.catalog.entity.Session;

import java.util.List;
import java.util.UUID;

public interface SessionRepository extends JpaRepository<Session, UUID> {
    List<Session> findAllByFilm_Id(UUID filmId);

    List<Session> findAllByHall_Id(UUID hallId);
}
