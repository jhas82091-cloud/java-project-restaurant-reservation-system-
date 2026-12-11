# Restaurant Table Reservation System

A Java Swing desktop application for booking tables in a restaurant.
Customers search for a free table by date, time slot and number of guests and book it.
The restaurant admin manages the tables and confirms or cancels reservations.

Course: Object Oriented Programming & Java Lab (PCC-CS593), Individual Mini-Project, 2026-27

- Name: ____surajkumar jha__________________
- University Roll No.: _______12130824016_______________

## Features

**Customer**
- Register and log in
- Search free tables by date, time slot and number of guests
- Book a table (status starts as PENDING)
- View own reservations and cancel one

**Admin**
- Add, view, update and delete restaurant tables
- View all reservations and filter them by date
- Confirm or cancel any reservation

**Booking rules:** no past dates, no bookings more than 60 days ahead, only the fixed time slots
(12:00, 14:00, 18:00, 20:00), guests cannot exceed the table's seats, and a table cannot be booked
twice for the same date and slot.

## Technologies

- Java 11 or newer (tested with JDK 21)
- Java Swing (user interface)
- JDBC with SQLite (library: `sqlite-jdbc-3.41.2.2.jar`, included in `lib/`)

No database server has to be installed. The database file `restaurant.db` is created automatically
in the folder from which the program is started.

## Folder structure

```
src/        Java source code (packages: model, exception, dao, service, ui, util)
lib/        sqlite-jdbc driver
database/   schema.sql (tables, constraints, sample data)
dist/       ready-to-run RTRS.jar with its lib folder
```

## How to run

### Option 1: the ready-made jar (quickest)

```
cd dist
java -jar RTRS.jar
```

On Windows you can also double-click `RTRS.jar`. Keep the `lib` folder next to the jar.

### Option 2: VS Code

1. Install the "Extension Pack for Java".
2. Open this project folder in VS Code (`.vscode/settings.json` already adds the driver from `lib/`).
3. Open `src/Main.java` and click Run.

### Option 3: command line

Windows:
```
dir /s /b src\*.java > sources.txt
mkdir out
javac -d out -cp "lib\sqlite-jdbc-3.41.2.2.jar" @sources.txt
java -cp "out;lib\sqlite-jdbc-3.41.2.2.jar" Main
```

Linux / macOS:
```
mkdir -p out
javac -d out -cp lib/sqlite-jdbc-3.41.2.2.jar $(find src -name "*.java")
java -cp "out:lib/sqlite-jdbc-3.41.2.2.jar" Main
```

### Rebuilding the jar

```
jar cfm dist/RTRS.jar manifest.txt -C out .
```

## First login

An admin account and six sample tables are created on the first start (demo data only):

| Role     | Email          | Password |
|----------|----------------|----------|
| Admin    | ************************* |
| Customer | use "Register" on the login screen | |

To start again from scratch, close the program and delete `restaurant.db`.

## Notes

- Passwords are stored as SHA-256 hashes, never as plain text.
- Database script: `database/schema.sql`.
