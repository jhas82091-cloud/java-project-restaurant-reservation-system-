package ui;

import exception.InvalidInputException;
import model.Customer;
import model.Reservation;
import service.ReservationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Customer screen: see own reservations and cancel one. */
public class MyReservationsPanel extends JPanel {

    private final Customer customer;
    private final ReservationService service;

    private final DefaultTableModel model =
            UIHelper.readOnlyModel("ID", "Table", "Date", "Time", "Guests", "Status");
    private final JTable table = UIHelper.createTable(model);
    private List<Reservation> reservations = new ArrayList<>();

    public MyReservationsPanel(Customer customer, ReservationService service) {
        this.customer = customer;
        this.service = service;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());   // column titles
        scroll.setBorder(BorderFactory.createTitledBorder("My reservations"));
        add(scroll, BorderLayout.CENTER);

        JButton cancelButton = new JButton("Cancel selected reservation");
        JButton refreshButton = new JButton("Refresh");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(cancelButton);
        bottom.add(refreshButton);
        add(bottom, BorderLayout.SOUTH);

        cancelButton.addActionListener(e -> cancelSelected());
        refreshButton.addActionListener(e -> refresh());
    }

    public void refresh() {
        try {
            reservations = service.getReservations(customer);
            model.setRowCount(0);
            for (Reservation r : reservations) {
                model.addRow(new Object[]{r.getReservationId(), "Table " + r.getTable().getTableNumber(),
                        r.getDate(), r.getTimeSlot(), r.getGuests(), r.getStatus()});
            }
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }

    private void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning(this, "Please select a reservation first.");
            return;
        }
        Reservation r = reservations.get(row);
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
