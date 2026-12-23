package integration;

import dto.*;
import exception.EmptyCartException;
import exception.InvoiceAlreadyExistsException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.inmemory.*;
import service.*;
import service.impl.*;

import java.math.BigDecimal;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/** Real services and repositories wired together, as in Main. */
class OrderFlowIT {

    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final InMemoryInvoiceRepository invoiceRepository = new InMemoryInvoiceRepository();

    private ProductService products;
    private CartService carts;
    private OrderService orders;
    private InvoiceService invoices;
    private int customerId;
    private int productId;

    @BeforeEach
    void setUp() {
        InMemoryProductRepository productRepository = new InMemoryProductRepository();
        InMemoryCustomerRepository customerRepository = new InMemoryCustomerRepository();
        InMemoryCartRepository cartRepository = new InMemoryCartRepository();
        InMemoryOrderRepository orderRepository = new InMemoryOrderRepository();

        products = new ProductServiceImpl(productRepository);
        carts = new CartServiceImpl(cartRepository, productRepository);
        invoices = new InvoiceServiceImpl(invoiceRepository, orderRepository);
        orders = new OrderServiceImpl(orderRepository, customerRepository, cartRepository,
            productRepository, invoices, executor);

        customerId = new CustomerServiceImpl(customerRepository).createCustomer(
            CustomerDTO.builder().firstName("Jan").lastName("Kowalski")
                .email("jan@example.com").build()).getId();
        productId = products.createElectronics(
            ProductDTO.builder().name("Headphones").price(new BigDecimal("100.00"))
                .quantity(10).build()).getId();
    }

    @AfterEach
    void shutDown() {
        executor.shutdownNow();
    }

    @Test
    void orderUpdatesStockClearsCartAndCreatesInvoice() {
        carts.addProduct(customerId, productId, 3);

        OrderDTO order = orders.createOrder(customerId, "  WELCOME10 ");

        assertEquals(new BigDecimal("270.00"), order.getTotalPrice());
        assertEquals("welcome10", order.getDiscountCode().toLowerCase());
        assertEquals(7, products.getAllProducts().get(0).getQuantity());
        assertTrue(carts.getCart(customerId).isEmpty());
        assertEquals(order.getTotalPrice(),
            invoiceRepository.findByOrderId(order.getId()).orElseThrow().getTotalPrice());
        assertThrows(InvoiceAlreadyExistsException.class,
            () -> invoices.createInvoice(order.getId()));
    }

    @Test
    void unknownDiscountCodeIsIgnored() {
        carts.addProduct(customerId, productId, 1);

        OrderDTO order = orders.createOrder(customerId, "nope");

        assertNull(order.getDiscountCode());
        assertEquals(new BigDecimal("100.00"), order.getTotalPrice());
    }

    @Test
    void asyncOrderCompletes() throws Exception {
        carts.addProduct(customerId, productId, 2);

        OrderDTO order = orders.createOrderAsync(customerId, null).get(5, TimeUnit.SECONDS);

        assertEquals(new BigDecimal("200.00"), order.getTotalPrice());
    }

    @Test
    void asyncFailureIsReportedThroughFuture() {
        CompletableFuture<OrderDTO> future = orders.createOrderAsync(customerId, null);

        ExecutionException thrown = assertThrows(ExecutionException.class,
            () -> future.get(5, TimeUnit.SECONDS));
        assertInstanceOf(EmptyCartException.class, thrown.getCause());
    }
}
