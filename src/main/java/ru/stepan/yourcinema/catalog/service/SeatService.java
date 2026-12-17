package ru.stepan.yourcinema.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.stepan.yourcinema.catalog.dto.response.SeatResponse;
import ru.stepan.yourcinema.catalog.exception.ResourceNotFoundException;
import ru.stepan.yourcinema.catalog.mapper.SeatMapper;
import ru.stepan.yourcinema.catalog.repository.HallRepository;
import ru.stepan.yourcinema.catalog.repository.SeatRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SeatService {
    private final SeatRepository seatRepository;
    private final HallRepository hallRepository;

    public List<SeatResponse> findAllByHallId(UUID hallId) {
        if (!hallRepository.existsById(hallId)) {
            throw new ResourceNotFoundException("Hall", hallId);
        }
        return seatRepository.findAllByHall_IdOrderByRowNumberAscSeatNumberAsc(hallId)
                .stream().map(SeatMapper::toDto).toList();
    }
}
