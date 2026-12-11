package dao;

import model.User;
import java.sql.SQLException;

/** Interface: says WHAT can be done with users in the database, not HOW. */
public interface UserDAO {
    User findByEmail(String email) throws SQLException;   // returns null if not found
    int insert(User user) throws SQLException;            // returns the new user id
}
