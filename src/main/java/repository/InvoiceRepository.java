package repository;

import model.Invoice;

import java.util.Optional;

public interface InvoiceRepository {
    void save(Invoice invoice);
    Optional<Invoice> findByOrderId(int orderId);
    void delete(Invoice invoice);
}
