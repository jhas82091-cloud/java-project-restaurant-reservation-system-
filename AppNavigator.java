package ui;

import model.User;

/** Lets any screen ask the main window to switch to another screen. */
public interface AppNavigator {
    void showLogin();
    void showRegister();
    void showDashboard(User user);
}
