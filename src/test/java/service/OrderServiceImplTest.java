package service;

import dto.InvoiceDTO;
import exception.CustomerNotFoundException;
import exception.EmptyCartException;
import exception.InsufficientStockException;
import exception.OrderProcessingException;
import model.Cart;
import model.Customer;
import model.Order;
import model.Product;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import repository.inmemory.*;
import service.impl.OrderServiceImpl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceImplTest {

    private final List<Order> savedOrders = new ArrayList<>();
    private final InMemoryOrderRepository orders = new InMemoryOrderRepository() {
        @Override
        public synchronized void save(Order order) {
            super.save(order);
            savedOrders.add(order);
        }
    };
    private final InMemoryCustomerRepository customers = new InMemoryCustomerRepository();
    private final InMemoryCartRepository carts = new InMemoryCartRepository();
    private final InMemoryProductRepository products = new InMemoryProductRepository();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Product product = new Product(1, "Mouse", BigDecimal.TEN, 5);

    @AfterEach
    void shutDown() {
        executor.shutdownNow();
    }

    @Test
    void failsForUnknownCustomer() {
        assertThrows(CustomerNotFoundException.class,
            () -> service(workingInvoices()).createOrder(42, null));
    }

    @Test
    void failsWithoutCart() {
        customers.save(new Customer(1, "Jan", "Kowalski", "jan@example.com"));

        assertThrows(EmptyCartException.class,
            () -> service(workingInvoices()).createOrder(1, null));
    }

    @Test
    void doesNotChangeAnythingWhenStockDropped() {
        Cart cart = prepareCart(3);
        product.setQuantity(2);

        assertThrows(InsufficientStockException.class,
            () -> service(workingInvoices()).createOrder(1, null));
        assertEquals(2, product.getQuantity());
        assertFalse(cart.isEmpty());
        assertTrue(savedOrders.isEmpty());
    }

    @Test
    void rollsBackWhenInvoiceCreationFails() {
        Cart cart = prepareCart(3);
        RuntimeException failure = new RuntimeException("boom");
        InvoiceService failing = new InvoiceService() {
            @Override
            public InvoiceDTO createInvoice(int orderId) {
                throw failure;
            }

            @Override
            public void deleteInvoiceByOrderId(int orderId) {
                fail("No invoice was created");
            }
        };

        OrderProcessingException thrown = assertThrows(OrderProcessingException.class,
            () -> service(failing).createOrder(1, null));

        assertSame(failure, thrown.getCause());
        assertEquals(5, product.getQuantity());
        assertEquals(3, cart.getItems().get(0).getQuantity());
        assertTrue(orders.findById(savedOrders.get(0).getId()).isEmpty());
    }

    private Cart prepareCart(int quantity) {
        customers.save(new Customer(1, "Jan", "Kowalski", "jan@example.com"));
        products.save(product);
        Cart cart = Cart.create();
        cart.addProduct(product, quantity);
        carts.save(1, cart);
        return cart;
    }

    private InvoiceService workingInvoices() {
        return new service.impl.InvoiceServiceImpl(new InMemoryInvoiceRepository(), orders);
    }

    private OrderService service(InvoiceService invoices) {
        return new OrderServiceImpl(orders, customers, carts, products, invoices, executor);
    }
}
