package ru.stepan.yourcinema.booking.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import ru.stepan.yourcinema.booking.entity.Booking;
import ru.stepan.yourcinema.booking.entity.BookingStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    Optional<Booking> findByIdAndUserId(UUID id, UUID userId);

    List<Booking> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Booking> findAllByStatusAndExpiresAtLessThanEqualOrderByIdAsc(BookingStatus status, Instant cutoff);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Booking> findLockedById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Booking> findAllBySessionIdAndStatusAndExpiresAtLessThanEqualOrderByIdAsc(
            UUID sessionId, BookingStatus status, Instant cutoff
    );
}
