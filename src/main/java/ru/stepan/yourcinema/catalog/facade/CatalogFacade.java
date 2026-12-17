package ru.stepan.yourcinema.catalog.facade;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.stepan.yourcinema.catalog.entity.Session;
import ru.stepan.yourcinema.catalog.exception.ResourceNotFoundException;
import ru.stepan.yourcinema.catalog.repository.SeatRepository;
import ru.stepan.yourcinema.catalog.repository.SessionRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogFacade {
    private final SessionRepository sessionRepository;
    private final SeatRepository seatRepository;

    public SessionInfo getSession(UUID sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", sessionId));
        return toSessionInfo(session);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public SessionInfo getLockedSession(UUID sessionId) {
        Session session = sessionRepository.findLockedById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", sessionId));
        return toSessionInfo(session);
    }

    private SessionInfo toSessionInfo(Session session) {
        return new SessionInfo(
                session.getId(),
                session.getHall().getId(),
                session.getStartTime(),
                session.getPrice(),
                session.getStatus(),
                session.getFilm().isHidden()
        );
    }

    public List<SeatInfo> getSeatsByHallId(UUID hallId) {
        return seatRepository.findAllByHall_IdOrderByRowNumberAscSeatNumberAsc(hallId).stream()
                .map(seat -> new SeatInfo(
                        seat.getId(), seat.getHall().getId(), seat.getRowNumber(), seat.getSeatNumber()
                ))
                .toList();
    }
}
