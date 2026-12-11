package ui;

import exception.InvalidInputException;
import model.RestaurantTable;
import service.TableService;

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
import java.util.ArrayList;
import java.util.List;

/** Admin screen: add, view, update and delete the restaurant's tables (CRUD). */
public class ManageTablesPanel extends JPanel {

    private final TableService service;

    private final DefaultTableModel model = UIHelper.readOnlyModel("Table No.", "Seats");
    private final JTable table = UIHelper.createTable(model);
    private final JTextField numberField = new JTextField(5);
    private final JTextField seatsField = new JTextField(5);
    private List<RestaurantTable> tables = new ArrayList<>();

    public ManageTablesPanel(TableService service) {
        this.service = service;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());   // column titles
        scroll.setBorder(BorderFactory.createTitledBorder("Restaurant tables"));
        add(scroll, BorderLayout.CENTER);

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update selected");
        JButton deleteButton = new JButton("Delete selected");
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        form.add(new JLabel("Table No.:"));
        form.add(numberField);
        form.add(new JLabel("Seats:"));
        form.add(seatsField);
        form.add(addButton);
        form.add(updateButton);
        form.add(deleteButton);
        add(form, BorderLayout.SOUTH);

        // selecting a row copies its values into the two text boxes
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < tables.size()) {
                numberField.setText(String.valueOf(tables.get(row).getTableNumber()));
                seatsField.setText(String.valueOf(tables.get(row).getSeats()));
            }
        });

        addButton.addActionListener(e -> addTable());
        updateButton.addActionListener(e -> updateTable());
        deleteButton.addActionListener(e -> deleteTable());
    }

    public void refresh() {
        try {
            tables = service.getAllTables();
            model.setRowCount(0);
            for (RestaurantTable t : tables) {
                model.addRow(new Object[]{t.getTableNumber(), t.getSeats()});
            }
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }

    private void addTable() {
        try {
            service.addTable(readNumber(numberField), readNumber(seatsField));
            numberField.setText("");
            seatsField.setText("");
            refresh();
        } catch (InvalidInputException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }

    private void updateTable() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning(this, "Please select a table to update.");
            return;
        }
        try {
            service.updateTable(tables.get(row), readNumber(numberField), readNumber(seatsField));
            refresh();
        } catch (InvalidInputException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }

    private void deleteTable() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning(this, "Please select a table to delete.");
            return;
        }
        RestaurantTable t = tables.get(row);
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete table " + t.getTableNumber() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteTable(t);
            numberField.setText("");
            seatsField.setText("");
            refresh();
        } catch (InvalidInputException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }

    // Reads a whole number from a text box, or explains the problem
    private int readNumber(JTextField field) throws InvalidInputException {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Table number and seats must be whole numbers.");
        }
    }
}
