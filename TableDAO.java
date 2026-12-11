package dao;

import model.RestaurantTable;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface TableDAO {
    List<RestaurantTable> findAll() throws SQLException;
    RestaurantTable findByNumber(int tableNumber) throws SQLException;   // null if not found
    List<RestaurantTable> findAvailable(LocalDate date, String timeSlot, int guests) throws SQLException;
    int insert(RestaurantTable table) throws SQLException;
    void update(RestaurantTable table) throws SQLException;
    void delete(int tableId) throws SQLException;
}
