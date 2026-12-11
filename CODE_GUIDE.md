# Code guide (for your own study and the viva)

Read this, then open each file and trace the flow yourself.
You must be able to explain the code and change small parts of it live.

## How the layers fit together

```
ui (Swing screens)  ->  service (rules)  ->  dao (SQL)  ->  SQLite file
                         uses model objects everywhere
```

A screen never writes SQL. A DAO never shows a message. Rules live only in `service`.

## Where each required OOP concept is used

| Concept | Where to point |
|---|---|
| Classes and objects | `model/*` (User, Customer, Admin, RestaurantTable, Reservation) |
| Constructors | every model class; `Customer` calls `super(...)` |
| Encapsulation | private fields + getters/setters in all model classes |
| Inheritance | `Customer` and `Admin` extend `User` |
| Abstraction / abstract class | `User` is abstract, with abstract method `getRole()` |
| Method overriding | `getRole()` in `Customer` and `Admin`; `toString()` in `RestaurantTable`, `Reservation` |
| Method overloading | `ReservationService.getAllReservations()` and `getAllReservations(LocalDate)` |
| Polymorphism | `MainFrame.showDashboard(User)`; `UserDAOImpl.insert` calls `user.getRole()` |
| Interfaces | `UserDAO`, `TableDAO`, `ReservationDAO` (implemented by `*DAOImpl`), `AppNavigator` (implemented by `MainFrame`) |
| Exception handling | custom `InvalidInputException`, `TableNotAvailableException`; try/catch/try-with-resources in dao and ui |
| Packages and access modifiers | six packages; private fields, public methods |
| Collections | `List<RestaurantTable>`, `List<Reservation>` (ArrayList) in dao, service and ui |
| JDBC | `util/DBConnection`, all `dao/*Impl` (PreparedStatement, ResultSet) |
| GUI | Swing classes in `ui/` |
| Input validation | `util/Validator`, rules in `UserService`, `TableService`, `ReservationService` |
| Frontend-backend integration | each panel calls a service, the service calls a DAO |

## Flow to be able to explain: "customer books a table"

1. `BookTablePanel.search()` reads date, slot and guests, and calls `ReservationService.findAvailableTables`.
2. The service validates the input, then `TableDAOImpl.findAvailable` runs one SQL query:
   tables with enough seats that have no active booking for that date and slot.
3. The customer selects a row and `BookTablePanel.book()` calls `ReservationService.book`.
4. The service checks the rules again, then `ReservationDAOImpl.insert` saves the row (status PENDING).
5. The admin opens "All Reservations" and `confirm` changes the status to CONFIRMED.

## Questions you should be ready for

- Why is `User` abstract? (A person is always a Customer or an Admin; it also forces `getRole()` to be written in each subclass.)
- Why use the DAO interfaces? (Services depend on the interface, so the storage can be changed without touching the rules.)
- How do you stop double booking? (Check in the service, plus a unique index in the database as a safety net.)
- Why `PreparedStatement`? (Prevents SQL injection and handles quoting of values.)
- Why are passwords hashed? (Plain text passwords would be readable by anyone who opens the database file.)
- What does try-with-resources do? (Closes the connection automatically, even when an exception occurs.)
- What is the difference between a checked and an unchecked exception? Which are yours?
