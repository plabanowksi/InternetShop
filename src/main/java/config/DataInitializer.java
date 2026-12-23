package config;

import dto.ComputerDTO;
import dto.CustomerDTO;
import dto.ProductDTO;
import dto.SmartphoneDTO;
import service.CustomerService;
import service.ProductService;

import java.math.BigDecimal;

/**
 * Initializes the online store with sample products and customer data.
 * Uses application services to create and store the initial data.
 */
public class DataInitializer {

    private final ProductService productService;
    private final CustomerService customerService;

    /**
     * Creates a data initializer with the required services.
     *
     * @param productService  service responsible for product creation
     * @param customerService service responsible for customer creation
     */
    public DataInitializer(ProductService productService, CustomerService customerService) {
        this.productService = productService;
        this.customerService = customerService;
    }

    /**
     * Initializes the store by creating sample products
     * and a sample customer.
     */
    public void initialize() {
        initializeProducts();
        initializeCustomer();
    }

    private void initializeProducts() {
        productService.createComputer(
            ComputerDTO.builder()
                .name("Gaming Laptop")
                .price(new BigDecimal("5999.99"))
                .quantity(10)
                .processor("i5 9600")
                .ram(16)
                .storage(512)
                .build()
        );

        productService.createComputer(
            ComputerDTO.builder()
                .name("Office Laptop")
                .price(new BigDecimal("3999.99"))
                .quantity(15)
                .processor("i5 9600")
                .ram(16)
                .storage(512)
                .build()
        );

        productService.createComputer(
            ComputerDTO.builder()
                .name("Workstation Laptop")
                .price(new BigDecimal("8999.99"))
                .quantity(5)
                .processor("i5 9600")
                .ram(16)
                .storage(512)
                .build()
        );

        productService.createSmartphone(
            SmartphoneDTO.builder()
                .name("iPhone 16")
                .price(new BigDecimal("3999.99"))
                .quantity(12)
                .color("black")
                .batteryCapacity(6000)
                .storage(128)
                .build()
        );

        productService.createSmartphone(
            SmartphoneDTO.builder()
                .name("Samsung Galaxy S25")
                .price(new BigDecimal("3499.99"))
                .quantity(20)
                .color("red")
                .batteryCapacity(7000)
                .storage(64)
                .build()
        );

        productService.createSmartphone(
            SmartphoneDTO.builder()
                .name("Samsung Galaxy S25")
                .price(new BigDecimal("2999.99"))
                .quantity(8)
                .color("white")
                .batteryCapacity(7500)
                .storage(128)
                .build()
        );

        productService.createElectronics(
            ProductDTO.builder()
                .name("Wireless Headphones")
                .price(new BigDecimal("499.99"))
                .quantity(30)
                .build()
        );

        productService.createElectronics(
            ProductDTO.builder()
                .name("Bluetooth Speaker")
                .price(new BigDecimal("299.99"))
                .quantity(25)
                .build()
        );

        productService.createElectronics(
            ProductDTO.builder()
                .name("Smart Watch")
                .price(new BigDecimal("799.99"))
                .quantity(18)
                .build()
        );
    }

    private void initializeCustomer() {
        customerService.createCustomer(
            CustomerDTO.builder()
                .firstName("pawel")
                .lastName("nowak")
                .email("nowak@gmail.com")
                .build()
        );
    }
}