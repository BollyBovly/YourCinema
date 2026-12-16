package ru.stepan.yourcinema.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.stepan.yourcinema.catalog.entity.Seat;

import java.util.List;
import java.util.UUID;

public interface SeatRepository extends JpaRepository<Seat, UUID> {
    List<Seat> findAllByHall_IdOrderByRowNumberAscSeatNumberAsc(UUID hallId);
}
