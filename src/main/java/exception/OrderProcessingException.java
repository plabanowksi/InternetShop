package exception;

public class OrderProcessingException extends RuntimeException {
    public OrderProcessingException(Throwable cause) {
        super("An error occurred while processing the order.", cause);
    }
}