package exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException() {
        super("Not enough products in stock.");
    }
}