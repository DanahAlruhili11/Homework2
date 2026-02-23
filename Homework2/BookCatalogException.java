//class for all custom errors in the library system
public class BookCatalogException extends Exception {
    public BookCatalogException(String message) { // Constructor
        super(message);
    }
}

// Exception thrown when ISBN is invalid
class InvalidISBNException extends BookCatalogException {
    public InvalidISBNException(String message) {// // Constructor that passes error message to super Exception class
        super(message);
    }
}

// Exception thrown when duplicate ISBN is detected
class DuplicateISBNException extends BookCatalogException {
    public DuplicateISBNException(String message) {
        super(message);
    }
}

// Exception thrown when a book record is malformed or missing fields
class MalformedBookEntryException extends BookCatalogException {
    public MalformedBookEntryException(String message) {
        super(message);
    }
}

// Exception thrown when program arguments are missing
class InsufficientArgumentsException extends BookCatalogException {
    public InsufficientArgumentsException(String message) {
        super(message);
    }
}

// Exception thrown when file name format is invalid
class InvalidFileNameException extends BookCatalogException {
    public InvalidFileNameException(String message) {
        super(message);
    }
}
