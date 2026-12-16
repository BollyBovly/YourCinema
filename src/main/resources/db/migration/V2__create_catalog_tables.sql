CREATE TABLE cinemas
(
    id      UUID PRIMARY KEY,
    name    VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL
);

CREATE TABLE halls
(
    id            UUID PRIMARY KEY,
    cinema_id     UUID         NOT NULL REFERENCES cinemas (id),
    name          VARCHAR(255) NOT NULL,
    CONSTRAINT uk_hall_cinema_name UNIQUE (cinema_id, name),
    rows_count    INT          NOT NULL,
    seats_per_row INT          NOT NULL,
    CONSTRAINT chk_halls_rows_positive CHECK (rows_count > 0),
    CONSTRAINT chk_halls_seats_positive CHECK (seats_per_row > 0)
);

CREATE TABLE seats
(
    id          UUID PRIMARY KEY,
    hall_id     UUID NOT NULL,
    row_number  INT  NOT NULL,
    seat_number INT  NOT NULL,

    CONSTRAINT fk_seats_hall
        FOREIGN KEY (hall_id) REFERENCES halls (id),

    CONSTRAINT uk_seats_hall_row_seat
        UNIQUE (hall_id, row_number, seat_number),

    CONSTRAINT chk_seats_row_positive
        CHECK (row_number > 0),

    CONSTRAINT chk_seats_number_positive
        CHECK (seat_number > 0)
);

CREATE TABLE films
(
    id               UUID PRIMARY KEY,
    title            VARCHAR(255) NOT NULL,
    description      TEXT,
    duration_minutes INT NOT NULL,
    cover_key        VARCHAR(255),
    is_hidden        BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT chk_films_duration_positive
        CHECK (duration_minutes > 0)
);

CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE sessions
(
    id         UUID PRIMARY KEY,
    film_id    UUID NOT NULL,
    hall_id    UUID NOT NULL,
    start_time TIMESTAMPTZ NOT NULL,
    end_time   TIMESTAMPTZ NOT NULL,
    price      NUMERIC(10, 2) NOT NULL,
    status     VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',

    CONSTRAINT fk_sessions_film
        FOREIGN KEY (film_id) REFERENCES films (id),

    CONSTRAINT fk_sessions_hall
        FOREIGN KEY (hall_id) REFERENCES halls (id),

    CONSTRAINT chk_sessions_price_positive
        CHECK (price > 0),

    CONSTRAINT chk_sessions_time
        CHECK (end_time > start_time),

    CONSTRAINT chk_sessions_status
        CHECK (status IN ('SCHEDULED', 'CANCELLED')),

    CONSTRAINT excl_sessions_hall_time
        EXCLUDE USING gist (
            hall_id WITH =,
            tstzrange(start_time, end_time, '[)') WITH &&
        )
        WHERE (status = 'SCHEDULED')
);