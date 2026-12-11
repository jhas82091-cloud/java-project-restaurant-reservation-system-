package model;

// "abstract" means: you can never create a plain User object.
// A user is always a Customer or an Admin.
public abstract class User {

    // "private" = hidden from other classes (this is encapsulation)
    private int userId;
    private String name;
    private String email;
    private String password;   // holds the SHA-256 hash of the password, never the plain text

    // Constructor: runs when a new object is created
    public User(int userId, String name, String email, String password) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Getters and setters: the only way other classes can reach the fields
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // Abstract method: no body here. Every subclass MUST write its own version.
    public abstract String getRole();
}
