package dao;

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

public class TableDAOImpl implements TableDAO {

    @Override
    public List<RestaurantTable> findAll() throws SQLException {
        String sql = "SELECT table_id, table_number, seats FROM restaurant_tables ORDER BY table_number";
        List<RestaurantTable> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public RestaurantTable findByNumber(int tableNumber) throws SQLException {
        String sql = "SELECT table_id, table_number, seats FROM restaurant_tables WHERE table_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, tableNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Tables that are big enough AND have no active booking for that date and slot.
     * Smallest suitable table comes first, so a couple is not given a 8-seater.
     */
    @Override
    public List<RestaurantTable> findAvailable(LocalDate date, String timeSlot, int guests) throws SQLException {
        String sql = "SELECT table_id, table_number, seats FROM restaurant_tables "
                + "WHERE seats >= ? AND table_id NOT IN ("
                + "  SELECT table_id FROM reservations "
                + "  WHERE reservation_date = ? AND time_slot = ? AND status <> 'CANCELLED') "
                + "ORDER BY seats, table_number";
        List<RestaurantTable> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, guests);
            ps.setString(2, date.toString());   // stored as text like 2026-12-20
            ps.setString(3, timeSlot);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public int insert(RestaurantTable table) throws SQLException {
        String sql = "INSERT INTO restaurant_tables (table_number, seats) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, table.getTableNumber());
            ps.setInt(2, table.getSeats());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    @Override
    public void update(RestaurantTable table) throws SQLException {
        String sql = "UPDATE restaurant_tables SET table_number = ?, seats = ? WHERE table_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, table.getTableNumber());
            ps.setInt(2, table.getSeats());
            ps.setInt(3, table.getTableId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int tableId) throws SQLException {
        String sql = "DELETE FROM restaurant_tables WHERE table_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            ps.executeUpdate();
        }
    }

    private RestaurantTable mapRow(ResultSet rs) throws SQLException {
        return new RestaurantTable(rs.getInt("table_id"), rs.getInt("table_number"), rs.getInt("seats"));
    }
}
