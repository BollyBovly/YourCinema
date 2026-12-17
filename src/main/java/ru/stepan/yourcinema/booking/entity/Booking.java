package ru.stepan.yourcinema.booking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "bookings")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    public Booking(UUID userId, UUID sessionId, Instant createdAt, Instant expiresAt) {
        this.userId = userId;
        this.sessionId = sessionId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public void confirm() {
        transitionFromPending(BookingStatus.CONFIRMED);
    }

    public void cancel() {
        transitionFromPending(BookingStatus.CANCELLED);
    }

    public void expire() {
        transitionFromPending(BookingStatus.EXPIRED);
    }

    private void transitionFromPending(BookingStatus targetStatus) {
        if (status != BookingStatus.PENDING) {
            throw new IllegalStateException("Only pending bookings can change status");
        }
        status = targetStatus;
    }
}
