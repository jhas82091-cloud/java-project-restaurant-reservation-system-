package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens connections to the SQLite database file (restaurant.db).
 * The file is created automatically in the folder the program is started from.
 */
public class DBConnection {

    private static final String URL = "jdbc:sqlite:restaurant.db";

    // private constructor: this class only has static methods, nobody should create an object of it
    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(URL);
        // SQLite ignores foreign keys unless we switch them on for every connection
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return con;
    }
}
