package model;

import java.time.LocalDate;

public class Reservation {

    private int reservationId;
    private Customer customer;          // which customer made it
    private RestaurantTable table;      // which table was booked
    private LocalDate date;
    private String timeSlot;            // e.g. "20:00"
    private int guests;
    private ReservationStatus status;

    public Reservation(int reservationId, Customer customer, RestaurantTable table,
                       LocalDate date, String timeSlot, int guests) {
        this.reservationId = reservationId;
        this.customer = customer;
        this.table = table;
        this.date = date;
        this.timeSlot = timeSlot;
        this.guests = guests;
        this.status = ReservationStatus.PENDING;   // every new booking starts as PENDING
    }

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }

    public Customer getCustomer() { return customer; }
    public RestaurantTable getTable() { return table; }
    public LocalDate getDate() { return date; }
    public String getTimeSlot() { return timeSlot; }
    public int getGuests() { return guests; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    // A method that changes the object's state
    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return "Reservation #" + reservationId + ": " + customer.getName() + ", "
                + table + ", " + date + " at " + timeSlot + ", "
                + guests + " guests [" + status + "]";
    }
}
