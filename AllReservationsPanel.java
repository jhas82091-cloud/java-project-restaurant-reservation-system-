package ui;

import exception.InvalidInputException;
import model.Reservation;
import service.ReservationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Admin screen: see every reservation, filter by date, confirm or cancel. */
public class AllReservationsPanel extends JPanel {

    private final ReservationService service;

    private final DefaultTableModel model = UIHelper.readOnlyModel(
            "ID", "Customer", "Phone", "Table", "Date", "Time", "Guests", "Status");
    private final JTable table = UIHelper.createTable(model);
    private final JTextField dateFilter = new JTextField(9);
    private List<Reservation> reservations = new ArrayList<>();

    public AllReservationsPanel(ReservationService service) {
        this.service = service;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JButton filterButton = new JButton("Show this date");
        JButton showAllButton = new JButton("Show all");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        top.add(new JLabel("Filter by date (yyyy-MM-dd):"));
        top.add(dateFilter);
        top.add(filterButton);
        top.add(showAllButton);
        add(top, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());   // column titles
        scroll.setBorder(BorderFactory.createTitledBorder("Reservations"));
        add(scroll, BorderLayout.CENTER);

        JButton confirmButton = new JButton("Confirm selected");
        JButton cancelButton = new JButton("Cancel selected");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        bottom.add(confirmButton);
        bottom.add(cancelButton);
        add(bottom, BorderLayout.SOUTH);

        filterButton.addActionListener(e -> filterByDate());
        showAllButton.addActionListener(e -> {
            dateFilter.setText("");
            refresh();
        });
        confirmButton.addActionListener(e -> confirmSelected());
        cancelButton.addActionListener(e -> cancelSelected());
    }

    /** Shows everything, or only the typed date if the filter box is not empty. */
    public void refresh() {
        try {
            if (dateFilter.getText().trim().isEmpty()) {
                reservations = service.getAllReservations();
            } else {
                LocalDate date = UIHelper.parseDate(dateFilter.getText());
                reservations = service.getAllReservations(date);   // the overloaded version
            }
            fillTable();
        } catch (InvalidInputException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }

    private void filterByDate() {
        if (dateFilter.getText().trim().isEmpty()) {
            UIHelper.showWarning(this, "Type a date first, or use 'Show all'.");
            return;
        }
        refresh();
    }

    private void fillTable() {
        model.setRowCount(0);
        for (Reservation r : reservations) {
            model.addRow(new Object[]{r.getReservationId(), r.getCustomer().getName(),
                    r.getCustomer().getPhone(), "Table " + r.getTable().getTableNumber(),
                    r.getDate(), r.getTimeSlot(), r.getGuests(), r.getStatus()});
        }
    }

    private Reservation selectedReservation() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning(this, "Please select a reservation first.");
            return null;
        }
        return reservations.get(row);
    }

    private void confirmSelected() {
        Reservation r = selectedReservation();
        if (r == null) {
            return;
        }
        try {
            service.confirm(r);
            refresh();
        } catch (InvalidInputException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }

    private void cancelSelected() {
        Reservation r = selectedReservation();
        if (r == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Cancel reservation #" + r.getReservationId() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.cancel(r);
            refresh();
        } catch (InvalidInputException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }
}
