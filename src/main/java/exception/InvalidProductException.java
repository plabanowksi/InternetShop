package exception;

public class InvalidProductException extends IllegalArgumentException {
    public InvalidProductException(String message) {
        super(message);
    }
}
