package ui;

import model.Admin;
import service.ReservationService;
import service.TableService;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

public class AdminDashboard extends JPanel {

    public AdminDashboard(AppNavigator navigator, Admin admin,
                          TableService tableService, ReservationService reservationService) {
        setLayout(new BorderLayout());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> navigator.showLogin());
        add(UIHelper.createHeader("Admin panel - " + admin.getName() + "  (" + admin.getRole() + ")",
                logoutButton), BorderLayout.NORTH);

        ManageTablesPanel tablesPanel = new ManageTablesPanel(tableService);
        AllReservationsPanel reservationsPanel = new AllReservationsPanel(reservationService);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Tables", tablesPanel);
        tabs.addTab("All Reservations", reservationsPanel);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == tablesPanel) {
                tablesPanel.refresh();
            } else {
                reservationsPanel.refresh();
            }
        });
        add(tabs, BorderLayout.CENTER);

        tablesPanel.refresh();   // the first tab is visible straight away
    }
}
