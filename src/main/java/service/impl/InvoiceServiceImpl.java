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

@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;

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

    @Override
    public void deleteInvoiceByOrderId(int orderId) {
        Invoice invoice = invoiceRepository.findByOrderId(orderId)
            .orElseThrow(InvoiceNotFoundException::new);

        invoiceRepository.delete(invoice);
    }
}
