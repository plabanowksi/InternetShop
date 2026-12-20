package service;

import dto.InvoiceDTO;

public interface InvoiceService {
    InvoiceDTO createInvoice(int orderId);
    void deleteInvoiceByOrderId(int orderId);
}
