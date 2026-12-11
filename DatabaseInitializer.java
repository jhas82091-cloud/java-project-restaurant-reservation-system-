package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates the tables on the first run and adds a default admin account
 * and a few sample restaurant tables. Safe to run every time the app starts.
 */
public class DatabaseInitializer {

    public static final String ADMIN_NAME = "Restaurant Admin";
    public static final String ADMIN_EMAIL = "admin@rtrs.com";
    public static final String ADMIN_PASSWORD = "admin123";   // demo account only

    // {table number, seats}
    public static final int[][] SAMPLE_TABLES = {{1, 2}, {2, 2}, {3, 4}, {4, 4}, {5, 6}, {6, 8}};

    public static final String[] SCHEMA = {
        "CREATE TABLE IF NOT EXISTS users ("
            + "user_id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "name TEXT NOT NULL, "
            + "email TEXT NOT NULL UNIQUE, "
            + "password_hash TEXT NOT NULL, "
            + "phone TEXT, "
            + "role TEXT NOT NULL CHECK (role IN ('CUSTOMER', 'ADMIN')))",

        "CREATE TABLE IF NOT EXISTS restaurant_tables ("
            + "table_id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "table_number INTEGER NOT NULL UNIQUE, "
            + "seats INTEGER NOT NULL CHECK (seats > 0))",

        "CREATE TABLE IF NOT EXISTS reservations ("
            + "reservation_id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "user_id INTEGER NOT NULL, "
            + "table_id INTEGER NOT NULL, "
            + "reservation_date TEXT NOT NULL, "
            + "time_slot TEXT NOT NULL, "
            + "guests INTEGER NOT NULL CHECK (guests > 0), "
            + "status TEXT NOT NULL DEFAULT 'PENDING' "
            + "CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED')), "
            + "FOREIGN KEY (user_id) REFERENCES users (user_id), "
            + "FOREIGN KEY (table_id) REFERENCES restaurant_tables (table_id) ON DELETE CASCADE)",

        // The database itself refuses two active bookings for the same table, date and slot
        "CREATE UNIQUE INDEX IF NOT EXISTS ux_active_booking "
            + "ON reservations (table_id, reservation_date, time_slot) WHERE status <> 'CANCELLED'"
    };

    private DatabaseInitializer() {
    }

    public static void initialize() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {
            for (String sql : SCHEMA) {
                st.execute(sql);
            }
            seedAdmin(con);
            seedTables(con);
        }
    }

    private static void seedAdmin(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")) {
            if (rs.next() && rs.getInt(1) == 0) {
                String sql = "INSERT INTO users (name, email, password_hash, phone, role) "
                        + "VALUES (?, ?, ?, NULL, 'ADMIN')";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, ADMIN_NAME);
                    ps.setString(2, ADMIN_EMAIL);
                    ps.setString(3, PasswordUtil.hash(ADMIN_PASSWORD));
                    ps.executeUpdate();
                }
            }
        }
    }

    private static void seedTables(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM restaurant_tables")) {
            if (rs.next() && rs.getInt(1) == 0) {
                String sql = "INSERT INTO restaurant_tables (table_number, seats) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    for (int[] t : SAMPLE_TABLES) {
                        ps.setInt(1, t[0]);
                        ps.setInt(2, t[1]);
                        ps.executeUpdate();
                    }
                }
            }
        }
    }
}
