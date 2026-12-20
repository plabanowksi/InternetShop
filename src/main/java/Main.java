import cli.StoreCLI;
import config.DataInitializer;
import repository.ProductRepository;
import repository.CustomerRepository;
import repository.CartRepository;
import repository.OrderRepository;
import repository.inmemory.InMemoryProductRepository;
import repository.inmemory.InMemoryCustomerRepository;
import repository.inmemory.InMemoryCartRepository;
import repository.inmemory.InMemoryOrderRepository;
import service.ProductService;
import service.CustomerService;
import service.CartService;
import service.OrderService;
import service.impl.ProductServiceImpl;
import service.impl.CustomerServiceImpl;
import service.impl.CartServiceImpl;
import service.impl.OrderServiceImpl;

public class Main {
    public static void main(String[] args) {
        ProductRepository productRepository = new InMemoryProductRepository();
        CustomerRepository customerRepository = new InMemoryCustomerRepository();
        CartRepository cartRepository = new InMemoryCartRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();

        ProductService productService = new ProductServiceImpl(productRepository);
        CustomerService customerService = new CustomerServiceImpl(customerRepository);
        CartService cartService = new CartServiceImpl(cartRepository, productRepository);
        OrderService orderService = new OrderServiceImpl(orderRepository, customerRepository, cartRepository, productRepository);

        DataInitializer initializer = new DataInitializer(productService, customerService);
        initializer.initialize();

        StoreCLI cli = new StoreCLI(productService, cartService, orderService);
        cli.start();
    }
}
