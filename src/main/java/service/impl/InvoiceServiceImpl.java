package service.impl;

import dto.InvoiceDTO;
import exception.InvoiceAlreadyExistsException;
import exception.InvoiceNotFoundException;
import exception.OrderNotFoundException;
import lombok.RequiredArgsConstructor;
import mapper.InvoiceMapper;
import model.Invoice;
import model.Order;
import repository.InvoiceRepository;
import repository.OrderRepository;
import service.InvoiceService;
import util.IdGenerator;

/**
 * Implements invoice management operations.
 * Handles invoice creation based on existing orders
 * and deletion of invoices associated with orders.
 */
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;

    /**
     * Creates an invoice for an existing order and saves it
     * in the invoice repository.
     *
     * @param orderId unique identifier of the order
     * @return DTO representing the created invoice
     * @throws OrderNotFoundException        if the order does not exist
     * @throws InvoiceAlreadyExistsException if an invoice
     *                                       has already been created for the order
     */
    @Override
    public InvoiceDTO createInvoice(int orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(OrderNotFoundException::new);

        if (invoiceRepository.findByOrderId(orderId).isPresent()) {
            throw new InvoiceAlreadyExistsException();
        }

        Invoice invoice = InvoiceMapper.toInvoice(
            order,
            IdGenerator.nextInvoiceId()
        );

        invoiceRepository.save(invoice);

        return InvoiceMapper.toDTO(invoice);
    }

    /**
     * Deletes the invoice associated with the specified order.
     *
     * @param orderId unique identifier of the order
     * @throws InvoiceNotFoundException if no invoice exists
     *                                  for the specified order
     */
    @Override
    public void deleteInvoiceByOrderId(int orderId) {
        Invoice invoice = invoiceRepository.findByOrderId(orderId)
            .orElseThrow(InvoiceNotFoundException::new);

        invoiceRepository.delete(invoice);
    }
}