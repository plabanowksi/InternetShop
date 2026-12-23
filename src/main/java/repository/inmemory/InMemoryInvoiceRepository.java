package repository.inmemory;

import model.Invoice;
import repository.InvoiceRepository;

import java.util.Optional;

/**
 * In-memory implementation of InvoiceRepository.
 * Stores invoice data using the collection provided by
 * InMemoryRepository.
 */
public class InMemoryInvoiceRepository
    extends InMemoryRepository<Invoice>
    implements InvoiceRepository {

    /**
     * Creates an invoice repository using the invoice ID
     * as the unique identifier.
     */
    public InMemoryInvoiceRepository() {
        super(Invoice::getId);
    }

    /**
     * Retrieves an invoice associated with the specified order.
     *
     * @param orderId unique order identifier
     * @return Optional containing the invoice if found,
     *         or an empty Optional otherwise
     */
    @Override
    public Optional<Invoice> findByOrderId(int orderId) {
        return entities.stream()
            .filter(invoice -> invoice.getOrderId() == orderId)
            .findFirst();
    }

    /**
     * Deletes an invoice from the repository.
     *
     * @param invoice invoice to delete
     * @throws IllegalArgumentException if the invoice is null
     *         or does not exist in the repository
     */
    @Override
    public void delete(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null.");
        }

        super.delete(invoice.getId());
    }
}