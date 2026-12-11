package ui;

import model.Customer;
import service.ReservationService;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

public class CustomerDashboard extends JPanel {

    public CustomerDashboard(AppNavigator navigator, Customer customer, ReservationService service) {
        setLayout(new BorderLayout());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> navigator.showLogin());
        add(UIHelper.createHeader("Welcome, " + customer.getName() + "  (" + customer.getRole() + ")",
                logoutButton), BorderLayout.NORTH);

        BookTablePanel bookPanel = new BookTablePanel(customer, service);
        MyReservationsPanel myPanel = new MyReservationsPanel(customer, service);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Book a Table", bookPanel);
        tabs.addTab("My Reservations", myPanel);
        // reload the list every time the customer opens that tab
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == myPanel) {
                myPanel.refresh();
            }
        });
        add(tabs, BorderLayout.CENTER);
    }
}
