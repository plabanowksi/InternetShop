import cli.StoreCLI;
import config.DataInitializer;
import repository.ProductRepository;
import repository.CustomerRepository;
import repository.CartRepository;
import repository.OrderRepository;
import repository.InvoiceRepository;
import repository.inmemory.InMemoryProductRepository;
import repository.inmemory.InMemoryCustomerRepository;
import repository.inmemory.InMemoryCartRepository;
import repository.inmemory.InMemoryOrderRepository;
import repository.inmemory.InMemoryInvoiceRepository;
import service.ProductService;
import service.CustomerService;
import service.CartService;
import service.OrderService;
import service.InvoiceService;
import service.impl.ProductServiceImpl;
import service.impl.CustomerServiceImpl;
import service.impl.CartServiceImpl;
import service.impl.OrderServiceImpl;
import service.impl.InvoiceServiceImpl;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        ProductRepository productRepository = new InMemoryProductRepository();
        CustomerRepository customerRepository = new InMemoryCustomerRepository();
        CartRepository cartRepository = new InMemoryCartRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        InvoiceRepository invoiceRepository = new InMemoryInvoiceRepository();

        ExecutorService orderExecutor = Executors.newFixedThreadPool(5);

        ProductService productService = new ProductServiceImpl(productRepository);
        CustomerService customerService = new CustomerServiceImpl(customerRepository);
        CartService cartService = new CartServiceImpl(cartRepository, productRepository);
        InvoiceService invoiceService = new InvoiceServiceImpl(invoiceRepository, orderRepository);
        OrderService orderService = new OrderServiceImpl(orderRepository, customerRepository, cartRepository, productRepository, invoiceService, orderExecutor);

        DataInitializer initializer = new DataInitializer(productService, customerService);
        initializer.initialize();

        StoreCLI cli = new StoreCLI(productService, cartService, orderService);

        try {
            cli.start();
        } finally {
            orderExecutor.shutdown();
            try {
                if (!orderExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                    orderExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                orderExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}