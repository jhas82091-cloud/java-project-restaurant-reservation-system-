package model;

public class RestaurantTable {

    private int tableId;
    private int tableNumber;
    private int seats;

    public RestaurantTable(int tableId, int tableNumber, int seats) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.seats = seats;
    }

    public int getTableId() { return tableId; }
    public void setTableId(int tableId) { this.tableId = tableId; }

    public int getTableNumber() { return tableNumber; }
    public void setTableNumber(int tableNumber) { this.tableNumber = tableNumber; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    @Override
    public String toString() {
        return "Table " + tableNumber + " (" + seats + " seats)";
    }
}
