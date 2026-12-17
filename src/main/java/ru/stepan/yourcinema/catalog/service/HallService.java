package ru.stepan.yourcinema.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.stepan.yourcinema.catalog.dto.request.CreateHallRequest;
import ru.stepan.yourcinema.catalog.dto.response.HallResponse;
import ru.stepan.yourcinema.catalog.entity.Cinema;
import ru.stepan.yourcinema.catalog.entity.Hall;
import ru.stepan.yourcinema.catalog.entity.Seat;
import ru.stepan.yourcinema.catalog.exception.CatalogConflictException;
import ru.stepan.yourcinema.catalog.exception.ResourceNotFoundException;
import ru.stepan.yourcinema.catalog.mapper.HallMapper;
import ru.stepan.yourcinema.catalog.repository.CinemaRepository;
import ru.stepan.yourcinema.catalog.repository.HallRepository;
import ru.stepan.yourcinema.catalog.repository.SeatRepository;
import ru.stepan.yourcinema.common.persistence.DatabaseConstraints;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HallService {
    private final HallRepository hallRepository;
    private final CinemaRepository cinemaRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public HallResponse create(CreateHallRequest request) {
        Cinema cinema = cinemaRepository.findById(request.cinemaId())
                .orElseThrow(() -> new ResourceNotFoundException("Cinema", request.cinemaId()));
        Hall hall = new Hall(cinema, request.name(), request.rowsCount(), request.seatsPerRow());
        try {
            hall = hallRepository.saveAndFlush(hall);
        } catch (DataIntegrityViolationException e) {
            if (DatabaseConstraints.isViolationOf(e, "uk_hall_cinema_name")) {
                throw new CatalogConflictException("A hall with this name already exists in the cinema", e);
            }
            throw e;
        }

        List<Seat> seats = new ArrayList<>();
        for (int row = 1; row <= hall.getRowsCount(); row++) {
            for (int number = 1; number <= hall.getSeatsPerRow(); number++) {
                seats.add(new Seat(hall, row, number));
            }
        }
        seatRepository.saveAll(seats);
        return HallMapper.toDto(hall);
    }

    public List<HallResponse> findAllByCinemaId(UUID cinemaId) {
        if (!cinemaRepository.existsById(cinemaId)) {
            throw new ResourceNotFoundException("Cinema", cinemaId);
        }
        return hallRepository.findAllByCinema_Id(cinemaId).stream().map(HallMapper::toDto).toList();
    }

    public HallResponse findById(UUID id) {
        return hallRepository.findById(id)
                .map(HallMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Hall", id));
    }
}
