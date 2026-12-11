package model;

// An enum is a fixed list of allowed values.
// A reservation can only ever be one of these three, so typos are impossible.
public enum ReservationStatus {
    PENDING,
    CONFIRMED,
    CANCELLED
}
