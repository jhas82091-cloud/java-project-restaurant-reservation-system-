-- Restaurant Table Reservation System - database script (SQLite)
-- The application creates these tables automatically on its first start.
-- This file documents the schema and can also be run by hand:  sqlite3 restaurant.db < schema.sql

CREATE TABLE IF NOT EXISTS users (
    user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    name          TEXT NOT NULL,
    email         TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    phone         TEXT,
    role          TEXT NOT NULL CHECK (role IN ('CUSTOMER', 'ADMIN'))
);

CREATE TABLE IF NOT EXISTS restaurant_tables (
    table_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    table_number INTEGER NOT NULL UNIQUE,
    seats        INTEGER NOT NULL CHECK (seats > 0)
);

CREATE TABLE IF NOT EXISTS reservations (
    reservation_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id          INTEGER NOT NULL,
    table_id         INTEGER NOT NULL,
    reservation_date TEXT NOT NULL,
    time_slot        TEXT NOT NULL,
    guests           INTEGER NOT NULL CHECK (guests > 0),
    status           TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED')),
    FOREIGN KEY (user_id)  REFERENCES users (user_id),
    FOREIGN KEY (table_id) REFERENCES restaurant_tables (table_id) ON DELETE CASCADE
);

-- Two active bookings for the same table, date and slot are not allowed
CREATE UNIQUE INDEX IF NOT EXISTS ux_active_booking
    ON reservations (table_id, reservation_date, time_slot) WHERE status <> 'CANCELLED';

-- Sample data (added by the application when the tables are empty)
-- Default admin: email admin@rtrs.com, password admin123 (stored as a SHA-256 hash)
INSERT INTO users (name, email, password_hash, phone, role)
VALUES ('Restaurant Admin', 'admin@rtrs.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', NULL, 'ADMIN');

INSERT INTO restaurant_tables (table_number, seats) VALUES (1, 2), (2, 2), (3, 4), (4, 4), (5, 6), (6, 8);
