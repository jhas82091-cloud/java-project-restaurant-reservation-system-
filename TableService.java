package service;

import dao.ReservationDAO;
import dao.TableDAO;
import exception.InvalidInputException;
import model.RestaurantTable;

import java.sql.SQLException;
import java.util.List;

/** Rules for adding, changing and deleting the restaurant's tables (admin work). */
public class TableService {

    private static final int MAX_SEATS = 20;

    private final TableDAO tableDAO;
    private final ReservationDAO reservationDAO;

    public TableService(TableDAO tableDAO, ReservationDAO reservationDAO) {
        this.tableDAO = tableDAO;
        this.reservationDAO = reservationDAO;
    }

    public List<RestaurantTable> getAllTables() throws SQLException {
        return tableDAO.findAll();
    }

    public RestaurantTable addTable(int tableNumber, int seats) throws InvalidInputException, SQLException {
        validate(tableNumber, seats);
        if (tableDAO.findByNumber(tableNumber) != null) {
            throw new InvalidInputException("Table number " + tableNumber + " already exists.");
        }
        RestaurantTable table = new RestaurantTable(0, tableNumber, seats);
        table.setTableId(tableDAO.insert(table));
        return table;
    }

    public void updateTable(RestaurantTable table, int newNumber, int newSeats)
            throws InvalidInputException, SQLException {
        validate(newNumber, newSeats);
        RestaurantTable sameNumber = tableDAO.findByNumber(newNumber);
        if (sameNumber != null && sameNumber.getTableId() != table.getTableId()) {
            throw new InvalidInputException("Table number " + newNumber + " is already used by another table.");
        }
        table.setTableNumber(newNumber);
        table.setSeats(newSeats);
        tableDAO.update(table);
    }

    public void deleteTable(RestaurantTable table) throws InvalidInputException, SQLException {
        if (reservationDAO.countActiveForTable(table.getTableId()) > 0) {
            throw new InvalidInputException("Table " + table.getTableNumber()
                    + " has active reservations. Cancel them first, then delete the table.");
        }
        tableDAO.delete(table.getTableId());
    }

    private void validate(int tableNumber, int seats) throws InvalidInputException {
        if (tableNumber < 1) {
            throw new InvalidInputException("Table number must be 1 or more.");
        }
        if (seats < 1 || seats > MAX_SEATS) {
            throw new InvalidInputException("Seats must be between 1 and " + MAX_SEATS + ".");
        }
    }
}
