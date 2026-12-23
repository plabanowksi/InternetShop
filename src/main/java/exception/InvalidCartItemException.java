package exception;

public class InvalidCartItemException extends RuntimeException {
    public InvalidCartItemException() {
        super("Invalid cart item. Product and quantity must be valid.");
    }
}