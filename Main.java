import ui.MainFrame;
import util.DatabaseInitializer;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Program starts here. */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // if the system look is not available, Java's default look is used
        }

        // All Swing work must run on the "event dispatch thread"
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseInitializer.initialize();      // creates tables on the first run
                new MainFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "The application could not start:\n" + e.getMessage()
                        + "\n\nCheck that the sqlite-jdbc jar from the lib folder is on the classpath.",
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
