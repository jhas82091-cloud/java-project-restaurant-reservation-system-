package exception;

// Thrown for bad input: past date, too many guests, empty fields, etc.
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
