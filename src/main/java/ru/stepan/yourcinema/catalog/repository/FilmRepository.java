package ru.stepan.yourcinema.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.stepan.yourcinema.catalog.entity.Film;

import java.util.List;
import java.util.UUID;

public interface FilmRepository extends JpaRepository<Film, UUID> {
    List<Film> findAllByHiddenFalse();
}
