package ru.stepan.yourcinema.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.stepan.yourcinema.catalog.entity.Hall;

import java.util.List;
import java.util.UUID;

public interface HallRepository extends JpaRepository<Hall, UUID> {
    List<Hall> findAllByCinema_Id(UUID cinemaId);
}
