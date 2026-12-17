ALTER TABLE sessions ADD CONSTRAINT uk_sessions_id_hall UNIQUE (id, hall_id);
ALTER TABLE seats ADD CONSTRAINT uk_seats_id_hall UNIQUE (id, hall_id);

CREATE TABLE bookings
(
    id          UUID PRIMARY KEY,
    user_id     UUID        NOT NULL REFERENCES users (id),
    session_id  UUID        NOT NULL REFERENCES sessions (id),
    status      VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at  TIMESTAMPTZ NOT NULL,

    CONSTRAINT chk_bookings_status
        CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'EXPIRED')),

    CONSTRAINT chk_bookings_expiration
        CHECK (expires_at > created_at),

    CONSTRAINT uk_bookings_id_session_status
        UNIQUE (id, session_id, status)
);

CREATE TABLE booked_seats
(
    id              UUID PRIMARY KEY,
    booking_id      UUID        NOT NULL,
    session_id      UUID        NOT NULL,
    seat_id         UUID        NOT NULL,
    hall_id         UUID        NOT NULL,
    booking_status  VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    -- Propagate booking status changes to the rows covered by the partial index.
    CONSTRAINT fk_booked_seats_booking
        FOREIGN KEY (booking_id, session_id, booking_status)
        REFERENCES bookings (id, session_id, status) ON UPDATE CASCADE,

    CONSTRAINT fk_booked_seats_session_hall
        FOREIGN KEY (session_id, hall_id) REFERENCES sessions (id, hall_id),

    CONSTRAINT fk_booked_seats_seat_hall
        FOREIGN KEY (seat_id, hall_id) REFERENCES seats (id, hall_id),

    CONSTRAINT uk_booked_seats_booking_seat
        UNIQUE (booking_id, seat_id)
);

CREATE UNIQUE INDEX uk_booked_seats_session_seat_active
    ON booked_seats (session_id, seat_id)
    WHERE booking_status IN ('PENDING', 'CONFIRMED');

CREATE INDEX idx_bookings_user_created_at ON bookings (user_id, created_at DESC);

CREATE INDEX idx_bookings_pending_expires_at ON bookings (expires_at)
    WHERE status = 'PENDING';
