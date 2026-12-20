
package repository.inmemory;

import model.Invoice;
import repository.InvoiceRepository;

import java.util.Optional;

public class InMemoryInvoiceRepository
    extends InMemoryRepository<Invoice>
    implements InvoiceRepository {

    public InMemoryInvoiceRepository() {
        super(Invoice::getId);
    }

    @Override
    public Optional<Invoice> findByOrderId(int orderId) {
        return entities.stream()
            .filter(invoice -> invoice.getOrderId() == orderId)
            .findFirst();
    }

    @Override
    public void delete(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null.");
        }

        super.delete(invoice.getId());
    }
}
