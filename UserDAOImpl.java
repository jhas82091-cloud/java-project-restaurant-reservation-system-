package dao;

import model.Admin;
import model.Customer;
import model.User;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** The class that really talks to the database. It implements the UserDAO interface. */
public class UserDAOImpl implements UserDAO {

    @Override
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT user_id, name, email, password_hash, phone, role FROM users WHERE email = ?";
        // try-with-resources closes the connection automatically, even if an error happens
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public int insert(User user) throws SQLException {
        String sql = "INSERT INTO users (name, email, password_hash, phone, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());   // already hashed by UserService
            if (user instanceof Customer) {
                ps.setString(4, ((Customer) user).getPhone());
            } else {
                ps.setString(4, null);
            }
            ps.setString(5, user.getRole());       // polymorphism: each subclass gives its own role
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    // Turns one database row into a Customer or an Admin object
    private User mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String hash = rs.getString("password_hash");
        if ("ADMIN".equals(rs.getString("role"))) {
            return new Admin(id, name, email, hash);
        }
        return new Customer(id, name, email, hash, rs.getString("phone"));
    }
}
