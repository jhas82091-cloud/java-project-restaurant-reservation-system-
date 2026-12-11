package dao;

import model.Reservation;
import model.ReservationStatus;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface ReservationDAO {
    int insert(Reservation reservation) throws SQLException;
    List<Reservation> findByCustomer(int userId) throws SQLException;
    List<Reservation> findAll() throws SQLException;
    List<Reservation> findByDate(LocalDate date) throws SQLException;
    boolean isTableBooked(int tableId, LocalDate date, String timeSlot) throws SQLException;
    int countActiveForTable(int tableId) throws SQLException;
    void updateStatus(int reservationId, ReservationStatus status) throws SQLException;
}
