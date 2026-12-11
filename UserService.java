package service;

import dao.UserDAO;
import exception.InvalidInputException;
import model.Customer;
import model.User;
import util.PasswordUtil;
import util.Validator;

import java.sql.SQLException;

/** Rules for registering and logging in. */
public class UserService {

    private final UserDAO userDAO;   // the interface type: this class does not care how data is stored

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public Customer register(String name, String email, String password, String confirmPassword, String phone)
            throws InvalidInputException, SQLException {

        if (!Validator.isNotEmpty(name)) {
            throw new InvalidInputException("Name cannot be empty.");
        }
        if (!Validator.isValidEmail(email == null ? null : email.trim())) {
            throw new InvalidInputException("Please enter a valid email address.");
        }
        if (!Validator.isValidPhone(phone == null ? null : phone.trim())) {
            throw new InvalidInputException("Phone number must be exactly 10 digits.");
        }
        if (password == null || password.length() < 6) {
            throw new InvalidInputException("Password must be at least 6 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            throw new InvalidInputException("Passwords do not match.");
        }

        String cleanEmail = email.trim().toLowerCase();
        if (userDAO.findByEmail(cleanEmail) != null) {
            throw new InvalidInputException("This email is already registered. Please log in.");
        }

        Customer customer = new Customer(0, name.trim(), cleanEmail,
                PasswordUtil.hash(password), phone.trim());
        customer.setUserId(userDAO.insert(customer));
        return customer;
    }

    /** Returns a Customer or an Admin object, depending on who the user really is. */
    public User login(String email, String password) throws InvalidInputException, SQLException {
        if (!Validator.isNotEmpty(email) || password == null || password.isEmpty()) {
            throw new InvalidInputException("Please enter your email and password.");
        }
        User user = userDAO.findByEmail(email.trim().toLowerCase());
        if (user == null || !user.getPassword().equals(PasswordUtil.hash(password))) {
            throw new InvalidInputException("Invalid email or password.");
        }
        return user;
    }
}
