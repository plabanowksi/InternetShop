package exception;

public class InvalidProductException extends RuntimeException {
    public InvalidProductException() {
        super("Invalid product data.");
    }
}