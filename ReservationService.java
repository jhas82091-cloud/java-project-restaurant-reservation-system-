package service;

import dao.ReservationDAO;
import dao.TableDAO;
import exception.InvalidInputException;
import exception.TableNotAvailableException;
import model.Customer;
import model.Reservation;
import model.ReservationStatus;
import model.RestaurantTable;
import util.TimeSlots;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** The brain of the project: all booking rules live here. */
public class ReservationService {

    private static final int MAX_GUESTS = 20;
    private static final int MAX_DAYS_AHEAD = 60;

    private final ReservationDAO reservationDAO;
    private final TableDAO tableDAO;

    public ReservationService(ReservationDAO reservationDAO, TableDAO tableDAO) {
        this.reservationDAO = reservationDAO;
        this.tableDAO = tableDAO;
    }

    /** Feature: search free tables for a date, slot and number of guests. */
    public List<RestaurantTable> findAvailableTables(LocalDate date, String slot, int guests)
            throws InvalidInputException, SQLException {
        validateBookingInput(date, slot, guests);
        return tableDAO.findAvailable(date, slot, guests);
    }

    /** Feature: book a table. Checks every rule before saving. */
    public Reservation book(Customer customer, RestaurantTable table, LocalDate date, String slot, int guests)
            throws InvalidInputException, TableNotAvailableException, SQLException {

        validateBookingInput(date, slot, guests);
        if (table == null) {
            throw new InvalidInputException("Please select a table.");
        }
        if (guests > table.getSeats()) {
            throw new InvalidInputException("Table " + table.getTableNumber() + " has only "
                    + table.getSeats() + " seats.");
        }
        if (reservationDAO.isTableBooked(table.getTableId(), date, slot)) {
            throw new TableNotAvailableException("Table " + table.getTableNumber()
                    + " is already booked on " + date + " at " + slot + ".");
        }

        Reservation reservation = new Reservation(0, customer, table, date, slot, guests);
        try {
            reservation.setReservationId(reservationDAO.insert(reservation));
        } catch (SQLException e) {
            // Safety net: if two people book at the same moment, the database index stops the second one
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                throw new TableNotAvailableException("Table " + table.getTableNumber()
                        + " was just booked by someone else. Please choose another table.");
            }
            throw e;
        }
        return reservation;
    }

    /** Feature: cancel a reservation (used by customers and by the admin). */
    public void cancel(Reservation reservation) throws InvalidInputException, SQLException {
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new InvalidInputException("This reservation is already cancelled.");
        }
        if (reservation.getDate().isBefore(LocalDate.now())) {
            throw new InvalidInputException("A reservation from a past date cannot be cancelled.");
        }
        reservationDAO.updateStatus(reservation.getReservationId(), ReservationStatus.CANCELLED);
        reservation.cancel();
    }

    /** Feature (admin): confirm a pending reservation. */
    public void confirm(Reservation reservation) throws InvalidInputException, SQLException {
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new InvalidInputException("Only a PENDING reservation can be confirmed.");
        }
        reservationDAO.updateStatus(reservation.getReservationId(), ReservationStatus.CONFIRMED);
        reservation.setStatus(ReservationStatus.CONFIRMED);
    }

    public List<Reservation> getReservations(Customer customer) throws SQLException {
        return reservationDAO.findByCustomer(customer.getUserId());
    }

    // Method overloading: same name, different parameters
    public List<Reservation> getAllReservations() throws SQLException {
        return reservationDAO.findAll();
    }

    public List<Reservation> getAllReservations(LocalDate date) throws SQLException {
        return reservationDAO.findByDate(date);
    }

    private void validateBookingInput(LocalDate date, String slot, int guests) throws InvalidInputException {
        if (date == null) {
            throw new InvalidInputException("Please enter a valid date.");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new InvalidInputException("You cannot book a date in the past.");
        }
        if (date.isAfter(LocalDate.now().plusDays(MAX_DAYS_AHEAD))) {
            throw new InvalidInputException("Bookings open only " + MAX_DAYS_AHEAD + " days ahead.");
        }
        if (!TimeSlots.isValid(slot)) {
            throw new InvalidInputException("Please choose one of the available time slots.");
        }
        if (date.equals(LocalDate.now()) && LocalTime.parse(slot).isBefore(LocalTime.now())) {
            throw new InvalidInputException("That time slot has already passed today.");
        }
        if (guests < 1 || guests > MAX_GUESTS) {
            throw new InvalidInputException("Number of guests must be between 1 and " + MAX_GUESTS + ".");
        }
    }
}
