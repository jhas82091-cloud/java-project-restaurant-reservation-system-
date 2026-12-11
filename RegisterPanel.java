package ui;

import exception.InvalidInputException;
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

public class RegisterPanel extends JPanel {

    private final AppNavigator navigator;
    private final UserService userService;

    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField confirmField = new JPasswordField(20);

    public RegisterPanel(AppNavigator navigator, UserService userService) {
        this.navigator = navigator;
        this.userService = userService;
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new GridBagLayout());

        JPanel box = new JPanel(new GridBagLayout());
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(24, 36, 24, 36)));

        JLabel title = new JLabel("Create a Customer Account", JLabel.CENTER);
        title.setFont(UIHelper.TITLE_FONT);
        title.setForeground(UIHelper.ACCENT);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 18, 0);
        box.add(title, c);

        UIHelper.addFormRow(box, 1, "Full name", nameField);
        UIHelper.addFormRow(box, 2, "Email", emailField);
        UIHelper.addFormRow(box, 3, "Phone (10 digits)", phoneField);
        UIHelper.addFormRow(box, 4, "Password (min 6)", passwordField);
        UIHelper.addFormRow(box, 5, "Confirm password", confirmField);

        JButton registerButton = new JButton("Register");
        JButton backButton = new JButton("Back to login");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(registerButton);
        buttons.add(backButton);
        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 6;
        c.gridwidth = 2;
        c.insets = new Insets(16, 0, 0, 0);
        box.add(buttons, c);

        registerButton.addActionListener(e -> doRegister());
        backButton.addActionListener(e -> navigator.showLogin());

        add(box);
    }

    private void doRegister() {
        try {
            userService.register(nameField.getText(), emailField.getText(),
                    new String(passwordField.getPassword()), new String(confirmField.getPassword()),
                    phoneField.getText());
            UIHelper.showInfo(this, "Account created. You can log in now.");
            navigator.showLogin();
        } catch (InvalidInputException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Database error: " + ex.getMessage());
        }
    }
}
