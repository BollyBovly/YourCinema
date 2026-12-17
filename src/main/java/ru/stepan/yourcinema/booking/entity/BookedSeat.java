package ru.stepan.yourcinema.booking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.util.UUID;

@Entity
@Table(name = "booked_seats")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class BookedSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "seat_id", nullable = false)
    private UUID seatId;

    @Column(name = "hall_id", nullable = false)
    private UUID hallId;

    // PostgreSQL sets the initial value and cascades changes from bookings.status.
    @Generated(event = EventType.INSERT)
    @Enumerated(EnumType.STRING)
    @Column(name = "booking_status", nullable = false, length = 20, insertable = false, updatable = false)
    private BookingStatus bookingStatus;

    public BookedSeat(Booking booking, UUID seatId, UUID hallId) {
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("Seats can only be added to pending bookings");
        }
        this.booking = booking;
        this.sessionId = booking.getSessionId();
        this.seatId = seatId;
        this.hallId = hallId;
    }
}
