package exception;

// Our own exception type, thrown when someone tries to double-book a table.
// "extends Exception" makes it a checked exception: callers MUST handle it.
public class TableNotAvailableException extends Exception {
    public TableNotAvailableException(String message) {
        super(message);
    }
}
