package ru.stepan.yourcinema.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.stepan.yourcinema.catalog.entity.Cinema;

import java.util.UUID;

public interface CinemaRepository extends JpaRepository<Cinema, UUID> {
}
