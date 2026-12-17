package ru.stepan.yourcinema.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.stepan.yourcinema.catalog.dto.request.CreateCinemaRequest;
import ru.stepan.yourcinema.catalog.dto.response.CinemaResponse;
import ru.stepan.yourcinema.catalog.entity.Cinema;
import ru.stepan.yourcinema.catalog.exception.ResourceNotFoundException;
import ru.stepan.yourcinema.catalog.mapper.CinemaMapper;
import ru.stepan.yourcinema.catalog.repository.CinemaRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CinemaService {
    private final CinemaRepository cinemaRepository;

    @Transactional
    public CinemaResponse create(CreateCinemaRequest request) {
        Cinema cinema = new Cinema(request.name(), request.address());
        return CinemaMapper.toDto(cinemaRepository.save(cinema));
    }

    public List<CinemaResponse> findAll() {
        return cinemaRepository.findAll().stream().map(CinemaMapper::toDto).toList();
    }

    public CinemaResponse findById(UUID id) {
        return cinemaRepository.findById(id)
                .map(CinemaMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema", id));
    }
}
