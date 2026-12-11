package dao;

import model.Customer;
import model.Reservation;
import model.ReservationStatus;
import model.RestaurantTable;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAOImpl implements ReservationDAO {

    // One query that joins the three tables, so each Reservation object gets its Customer and Table
    private static final String BASE_SELECT =
            "SELECT r.reservation_id, r.reservation_date, r.time_slot, r.guests, r.status, "
            + "u.user_id, u.name, u.email, u.phone, t.table_id, t.table_number, t.seats "
            + "FROM reservations r "
            + "JOIN users u ON r.user_id = u.user_id "
            + "JOIN restaurant_tables t ON r.table_id = t.table_id ";

    private static final String ORDER = " ORDER BY r.reservation_date, r.time_slot, t.table_number";

    @Override
    public int insert(Reservation r) throws SQLException {
        String sql = "INSERT INTO reservations (user_id, table_id, reservation_date, time_slot, guests, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getCustomer().getUserId());
            ps.setInt(2, r.getTable().getTableId());
            ps.setString(3, r.getDate().toString());
            ps.setString(4, r.getTimeSlot());
            ps.setInt(5, r.getGuests());
            ps.setString(6, r.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    @Override
    public List<Reservation> findByCustomer(int userId) throws SQLException {
        return query(BASE_SELECT + "WHERE r.user_id = ?" + ORDER, String.valueOf(userId));
    }

    @Override
    public List<Reservation> findAll() throws SQLException {
        return query(BASE_SELECT + ORDER);
    }

    @Override
    public List<Reservation> findByDate(LocalDate date) throws SQLException {
        return query(BASE_SELECT + "WHERE r.reservation_date = ?" + ORDER, date.toString());
    }

    @Override
    public boolean isTableBooked(int tableId, LocalDate date, String timeSlot) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations "
                + "WHERE table_id = ? AND reservation_date = ? AND time_slot = ? AND status <> 'CANCELLED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            ps.setString(2, date.toString());
            ps.setString(3, timeSlot);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public int countActiveForTable(int tableId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations WHERE table_id = ? AND status <> 'CANCELLED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public void updateStatus(int reservationId, ReservationStatus status) throws SQLException {
        String sql = "UPDATE reservations SET status = ? WHERE reservation_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, reservationId);
            ps.executeUpdate();
        }
    }

    // Runs a SELECT with optional text parameters and converts every row into a Reservation
    private List<Reservation> query(String sql, String... params) throws SQLException {
        List<Reservation> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        // The password is not needed here, so an empty text is passed
        Customer customer = new Customer(rs.getInt("user_id"), rs.getString("name"),
                rs.getString("email"), "", rs.getString("phone"));
        RestaurantTable table = new RestaurantTable(rs.getInt("table_id"),
                rs.getInt("table_number"), rs.getInt("seats"));
        Reservation r = new Reservation(rs.getInt("reservation_id"), customer, table,
                LocalDate.parse(rs.getString("reservation_date")),
                rs.getString("time_slot"), rs.getInt("guests"));
        r.setStatus(ReservationStatus.valueOf(rs.getString("status")));
        return r;
    }
}
