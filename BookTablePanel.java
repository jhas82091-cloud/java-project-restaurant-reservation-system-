package ui;

import exception.InvalidInputException;
import exception.TableNotAvailableException;
import model.Customer;
import model.Reservation;
import model.RestaurantTable;
import service.ReservationService;
import util.TimeSlots;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Customer screen: search for free tables, then book one. */
public class BookTablePanel extends JPanel {

    private final Customer customer;
    private final ReservationService service;

    private final JTextField dateField = new JTextField(LocalDate.now().plusDays(1).toString(), 9);
    private final JComboBox<String> slotBox = new JComboBox<>(TimeSlots.ALL);
    private final JSpinner guestsSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));

    private final DefaultTableModel model = UIHelper.readOnlyModel("Table No.", "Seats");
    private final JTable resultTable = UIHelper.createTable(model);
    private List<RestaurantTable> results = new ArrayList<>();   // same order as the rows on screen

    public BookTablePanel(Customer customer, ReservationService service) {
        this.customer = customer;
        this.service = service;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        searchBar.add(new JLabel("Date (yyyy-MM-dd):"));
        searchBar.add(dateField);
        searchBar.add(new JLabel("Time slot:"));
        searchBar.add(slotBox);
        searchBar.add(new JLabel("Guests:"));
        searchBar.add(guestsSpinner);
        JButton searchButton = new JButton("Search tables");
        searchBar.add(searchButton);
        add(searchBar, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(resultTable);
        scroll.setColumnHeaderView(resultTable.getTableHeader());   // column titles
        scroll.setBorder(BorderFactory.createTitledBorder("Available tables (smallest suitable table first)"));
        add(scroll, BorderLayout.CENTER);

        JButton bookButton = new JButton("Book selected table");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(bookButton);
        bottom.add(new JLabel("New bookings stay PENDING until the restaurant confirms them."));
        add(bottom, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> search());
        bookButton.addActionListener(e -> book());
    }

    private void search() {
        try {
            LocalDate date = UIHelper.parseDate(dateField.getText());
            String slot = (String) slotBox.getSelectedItem();
            int guests = (Integer) guestsSpinner.getValue();

            results = service.findAvailableTables(date, slot, guests);
            model.setRowCount(0);
            for (RestaurantTable t : results) {
                model.addRow(new Object[]{t.getTableNumber(), t.getSeats()});
            }
            if (results.isEmpty()) {
                UIHelper.showInfo(this, "No table is free for that date, slot and group size. "
                        + "Please try another time slot or date.");
            }
        } catch (InvalidInputException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }

    private void book() {
        int row = resultTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning(this, "Please search and select a table first.");
            return;
        }
        try {
            RestaurantTable table = results.get(row);
            LocalDate date = UIHelper.parseDate(dateField.getText());
            String slot = (String) slotBox.getSelectedItem();
            int guests = (Integer) guestsSpinner.getValue();

            Reservation r = service.book(customer, table, date, slot, guests);

            UIHelper.showInfo(this, "Reservation #" + r.getReservationId() + " created.\n"
                    + "Table " + table.getTableNumber() + " on " + date + " at " + slot
                    + " for " + guests + " guests.\nStatus: " + r.getStatus());
            model.setRowCount(0);                 // the table is not free any more
            results = new ArrayList<>();
        } catch (InvalidInputException | TableNotAvailableException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }
}
