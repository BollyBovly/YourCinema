package ru.stepan.yourcinema.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.stepan.yourcinema.booking.entity.BookedSeat;
import ru.stepan.yourcinema.booking.entity.BookingStatus;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface BookedSeatRepository extends JpaRepository<BookedSeat, UUID> {
    List<BookedSeat> findAllByBooking_Id(UUID bookingId);

    List<BookedSeat> findAllBySessionIdAndBookingStatusIn(UUID sessionId, Collection<BookingStatus> statuses);
}
