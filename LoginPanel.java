package ui;

import exception.InvalidInputException;
import model.User;
import service.UserService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

public class LoginPanel extends JPanel {

    private final AppNavigator navigator;
    private final UserService userService;

    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    public LoginPanel(AppNavigator navigator, UserService userService) {
        this.navigator = navigator;
        this.userService = userService;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new GridBagLayout());   // centres the login box in the window

        JPanel box = new JPanel(new GridBagLayout());
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(24, 36, 24, 36)));

        JLabel title = new JLabel("Restaurant Table Reservation", JLabel.CENTER);
        title.setFont(UIHelper.TITLE_FONT);
        title.setForeground(UIHelper.ACCENT);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 18, 0);
        box.add(title, c);

        UIHelper.addFormRow(box, 1, "Email", emailField);
        UIHelper.addFormRow(box, 2, "Password", passwordField);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("New customer? Register");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(loginButton);
        buttons.add(registerButton);
        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.insets = new Insets(16, 0, 0, 0);
        box.add(buttons, c);

        loginButton.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());   // pressing Enter also logs in
        registerButton.addActionListener(e -> navigator.showRegister());

        add(box);
    }

    private void doLogin() {
        try {
            User user = userService.login(emailField.getText(), new String(passwordField.getPassword()));
            navigator.showDashboard(user);
        } catch (InvalidInputException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }
}
