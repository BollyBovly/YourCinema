package ru.stepan.yourcinema.booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.stepan.yourcinema.booking.dto.request.CreateBookingRequest;
import ru.stepan.yourcinema.booking.dto.response.BookedSeatResponse;
import ru.stepan.yourcinema.booking.dto.response.BookingResponse;
import ru.stepan.yourcinema.booking.dto.response.SessionSeatResponse;
import ru.stepan.yourcinema.booking.entity.BookedSeat;
import ru.stepan.yourcinema.booking.entity.Booking;
import ru.stepan.yourcinema.booking.entity.BookingStatus;
import ru.stepan.yourcinema.booking.exception.BookingConflictException;
import ru.stepan.yourcinema.booking.exception.BookingNotFoundException;
import ru.stepan.yourcinema.booking.exception.InvalidSeatSelectionException;
import ru.stepan.yourcinema.booking.exception.SeatAlreadyBookedException;
import ru.stepan.yourcinema.booking.mapper.BookedSeatMapper;
import ru.stepan.yourcinema.booking.mapper.BookingMapper;
import ru.stepan.yourcinema.booking.mapper.SessionSeatMapper;
import ru.stepan.yourcinema.booking.repository.BookedSeatRepository;
import ru.stepan.yourcinema.booking.repository.BookingRepository;
import ru.stepan.yourcinema.catalog.entity.SessionStatus;
import ru.stepan.yourcinema.catalog.facade.CatalogFacade;
import ru.stepan.yourcinema.catalog.facade.SeatInfo;
import ru.stepan.yourcinema.catalog.facade.SessionInfo;
import ru.stepan.yourcinema.common.persistence.DatabaseConstraints;
import ru.stepan.yourcinema.user.facade.UserFacade;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingService {
    private static final Duration HOLD_DURATION = Duration.ofMinutes(15);
    private static final List<BookingStatus> OCCUPIED_STATUSES = List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);
    private static final String ACTIVE_SEAT_INDEX = "uk_booked_seats_session_seat_active";

    private final BookingRepository bookingRepository;
    private final BookedSeatRepository bookedSeatRepository;
    private final UserFacade userFacade;
    private final CatalogFacade catalogFacade;

    @Transactional
    public BookingResponse create(CreateBookingRequest request, String email) {
        UUID userId = userFacade.getUserIdByEmail(email);
        SessionInfo session = catalogFacade.getLockedSession(request.sessionId());
        checkBookable(session);

        List<SeatInfo> hallSeats = catalogFacade.getSeatsByHallId(session.hallId());
        List<SeatInfo> selectedSeats = selectSeats(request.seatIds(), hallSeats);
        expireSessionBookings(session.id());

        Instant createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        checkSessionStart(session, createdAt);
        Instant expiresAt = createdAt.plus(HOLD_DURATION);
        if (session.startTime().isBefore(expiresAt)) {
            expiresAt = session.startTime();
        }

        Booking booking = bookingRepository.save(new Booking(userId, session.id(), createdAt, expiresAt));
        List<BookedSeat> bookedSeats = selectedSeats.stream()
                .sorted(Comparator.comparing(SeatInfo::id))
                .map(seat -> new BookedSeat(booking, seat.id(), session.hallId()))
                .toList();
        try {
            bookedSeatRepository.saveAll(bookedSeats);
            bookedSeatRepository.flush();
        } catch (DataIntegrityViolationException e) {
            if (DatabaseConstraints.isViolationOf(e, ACTIVE_SEAT_INDEX)) {
                throw new SeatAlreadyBookedException(e);
            }
            throw e;
        }
        return toResponse(booking, selectedSeats);
    }

    public BookingResponse findById(UUID id, String email) {
        UUID userId = userFacade.getUserIdByEmail(email);
        Booking booking = bookingRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new BookingNotFoundException(id));
        return toResponse(booking);
    }

    public List<BookingResponse> findAllByUser(String email) {
        UUID userId = userFacade.getUserIdByEmail(email);
        return bookingRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void cancel(UUID id, String email) {
        UUID userId = userFacade.getUserIdByEmail(email);
        Booking booking = bookingRepository.findLockedById(id)
                .filter(candidate -> candidate.getUserId().equals(userId))
                .orElseThrow(() -> new BookingNotFoundException(id));
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BookingConflictException("Only pending bookings can be cancelled");
        }
        SessionInfo session = catalogFacade.getSession(booking.getSessionId());
        Instant now = Instant.now();
        if (!booking.getExpiresAt().isAfter(now) || !session.startTime().isAfter(now)) {
            throw new BookingConflictException("The booking cancellation period has ended");
        }
        booking.cancel();
    }

    @Transactional
    public List<SessionSeatResponse> findSessionSeats(UUID sessionId) {
        SessionInfo session = catalogFacade.getSession(sessionId);
        expireSessionBookings(sessionId);
        Set<UUID> occupiedIds = bookedSeatRepository.findAllBySessionIdAndBookingStatusIn(sessionId, OCCUPIED_STATUSES)
                .stream().map(BookedSeat::getSeatId).collect(Collectors.toSet());
        return catalogFacade.getSeatsByHallId(session.hallId()).stream()
                .map(seat -> SessionSeatMapper.toDto(seat, !occupiedIds.contains(seat.id())))
                .toList();
    }

    @Transactional
    public void expireBookings() {
        List<Booking> expired = bookingRepository.findAllByStatusAndExpiresAtLessThanEqualOrderByIdAsc(
                BookingStatus.PENDING, Instant.now()
        );
        expireLockedBookings(expired);
    }

    private void expireSessionBookings(UUID sessionId) {
        List<Booking> expired = bookingRepository.findAllBySessionIdAndStatusAndExpiresAtLessThanEqualOrderByIdAsc(
                sessionId, BookingStatus.PENDING, Instant.now()
        );
        expireLockedBookings(expired);
        bookingRepository.flush();
    }

    private void expireLockedBookings(List<Booking> bookings) {
        Instant now = Instant.now();
        for (Booking booking : bookings) {
            if (booking.getStatus() == BookingStatus.PENDING && !booking.getExpiresAt().isAfter(now)) {
                booking.expire();
            }
        }
    }

    private void checkBookable(SessionInfo session) {
        if (session.status() != SessionStatus.SCHEDULED) {
            throw new BookingConflictException("Only scheduled sessions can be booked");
        }
        if (session.filmHidden()) {
            throw new BookingConflictException("Sessions for hidden films cannot be booked");
        }
        checkSessionStart(session, Instant.now());
    }

    private void checkSessionStart(SessionInfo session, Instant now) {
        if (!session.startTime().isAfter(now)) {
            throw new BookingConflictException("The session has already started");
        }
    }

    private List<SeatInfo> selectSeats(List<UUID> seatIds, List<SeatInfo> hallSeats) {
        if (seatIds == null || seatIds.isEmpty()) {
            throw new InvalidSeatSelectionException("Select at least one seat");
        }
        Set<UUID> selectedIds = new HashSet<>(seatIds);
        if (selectedIds.size() != seatIds.size()) {
            throw new InvalidSeatSelectionException("Each seat can only be selected once");
        }
        List<SeatInfo> selected = hallSeats.stream().filter(seat -> selectedIds.contains(seat.id())).toList();
        if (selected.size() != selectedIds.size()) {
            throw new InvalidSeatSelectionException("All selected seats must belong to the session hall");
        }
        return selected;
    }

    private BookingResponse toResponse(Booking booking) {
        List<BookedSeat> bookedSeats = bookedSeatRepository.findAllByBooking_Id(booking.getId());
        if (bookedSeats.isEmpty()) {
            return BookingMapper.toDto(booking, List.of());
        }
        Set<UUID> bookedIds = bookedSeats.stream().map(BookedSeat::getSeatId).collect(Collectors.toSet());
        List<SeatInfo> seats = catalogFacade.getSeatsByHallId(bookedSeats.getFirst().getHallId()).stream()
                .filter(seat -> bookedIds.contains(seat.id()))
                .toList();
        return toResponse(booking, seats);
    }

    private BookingResponse toResponse(Booking booking, List<SeatInfo> seats) {
        List<BookedSeatResponse> bookedSeats = seats.stream().map(BookedSeatMapper::toDto).toList();
        return BookingMapper.toDto(booking, bookedSeats);
    }
}
