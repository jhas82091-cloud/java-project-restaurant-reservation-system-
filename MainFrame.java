package ui;

import dao.ReservationDAO;
import dao.ReservationDAOImpl;
import dao.TableDAO;
import dao.TableDAOImpl;
import dao.UserDAO;
import dao.UserDAOImpl;
import model.Admin;
import model.Customer;
import model.User;
import service.ReservationService;
import service.TableService;
import service.UserService;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.Dimension;

/** The one and only window. It swaps the screen shown inside it. */
public class MainFrame extends JFrame implements AppNavigator {

    private final UserService userService;
    private final TableService tableService;
    private final ReservationService reservationService;

    public MainFrame() {
        super("Restaurant Table Reservation System");

        // Build the layers from the bottom up: DAO -> service -> screens
        UserDAO userDAO = new UserDAOImpl();
        TableDAO tableDAO = new TableDAOImpl();
        ReservationDAO reservationDAO = new ReservationDAOImpl();
        userService = new UserService(userDAO);
        tableService = new TableService(tableDAO, reservationDAO);
        reservationService = new ReservationService(reservationDAO, tableDAO);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 600);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);   // centre on screen
        showLogin();
    }

    @Override
    public void showLogin() {
        setScreen(new LoginPanel(this, userService));
    }

    @Override
    public void showRegister() {
        setScreen(new RegisterPanel(this, userService));
    }

    @Override
    public void showDashboard(User user) {
        // Polymorphism: 'user' is a User variable, but the object is really a Customer or an Admin
        if (user instanceof Admin) {
            setScreen(new AdminDashboard(this, (Admin) user, tableService, reservationService));
        } else {
            setScreen(new CustomerDashboard(this, (Customer) user, reservationService));
        }
    }

    private void setScreen(JPanel panel) {
        setContentPane(panel);
        revalidate();
        repaint();
    }
}
