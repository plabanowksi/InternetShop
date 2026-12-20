package exception;

public class InvoiceAlreadyExistsException extends RuntimeException {
    public InvoiceAlreadyExistsException() {
        super("Invoice for this order already exists.");
    }
}
