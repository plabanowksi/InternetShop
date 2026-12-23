package service;

import dto.InvoiceDTO;
import exception.InvoiceAlreadyExistsException;
import exception.InvoiceNotFoundException;
import exception.OrderNotFoundException;
import model.Cart;
import model.Customer;
import model.Order;
import model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.inmemory.InMemoryInvoiceRepository;
import repository.inmemory.InMemoryOrderRepository;
import service.impl.InvoiceServiceImpl;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceServiceImplTest {

    private final InMemoryInvoiceRepository invoices = new InMemoryInvoiceRepository();
    private final InMemoryOrderRepository orders = new InMemoryOrderRepository();
    private final InvoiceService service = new InvoiceServiceImpl(invoices, orders);

    @BeforeEach
    void setUp() {
        Cart cart = Cart.create();
        cart.addProduct(new Product(1, "Mouse", new BigDecimal("50.00"), 5), 2);
        Customer customer = new Customer(1, "Jan", "Kowalski", "jan@example.com");
        orders.save(new Order(7, customer, cart, null));
    }

    @Test
    void createsAndSavesInvoiceFromOrder() {
        InvoiceDTO invoice = service.createInvoice(7);

        assertEquals(7, invoice.getOrderId());
        assertEquals("INV/" + invoice.getId(), invoice.getInvoiceNumber());
        assertEquals("Jan Kowalski", invoice.getCustomerName());
        assertEquals("jan@example.com", invoice.getCustomerEmail());
        assertEquals(1, invoice.getItems().size());
        assertEquals(2, invoice.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("100.00"), invoice.getTotalPrice());
        assertNull(invoice.getDiscountCode());
        assertTrue(invoices.findByOrderId(7).isPresent());
    }

    @Test
    void failsForUnknownOrder() {
        assertThrows(OrderNotFoundException.class, () -> service.createInvoice(99));
    }

    @Test
    void doesNotCreateSecondInvoiceForSameOrder() {
        service.createInvoice(7);

        assertThrows(InvoiceAlreadyExistsException.class, () -> service.createInvoice(7));
    }

    @Test
    void deletesInvoiceByOrderId() {
        service.createInvoice(7);

        service.deleteInvoiceByOrderId(7);

        assertTrue(invoices.findByOrderId(7).isEmpty());
    }

    @Test
    void deletingMissingInvoiceFails() {
        assertThrows(InvoiceNotFoundException.class, () -> service.deleteInvoiceByOrderId(7));
    }
}
