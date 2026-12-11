package model;

// "extends" means Customer gets everything User has (inheritance)
public class Customer extends User {

    private String phone;

    public Customer(int userId, String name, String email, String password, String phone) {
        super(userId, name, email, password);   // call the User constructor first
        this.phone = phone;
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    // @Override tells Java we are replacing the abstract method from User
    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}
