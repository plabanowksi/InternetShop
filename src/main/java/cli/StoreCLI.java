package cli;

import config.TimeConfig;
import dto.CartDTO;
import dto.OrderDTO;
import dto.ProductDTO;
import service.CartService;
import service.OrderService;
import service.ProductService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Provides a command-line interface for interacting with the online store.
 * Allows customers to browse products, manage their shopping cart,
 * place orders and apply discount codes.
 */
public class StoreCLI {
    private static final int CUSTOMER_ID = 1;
    private static final DateTimeFormatter DATE_FORMATTER =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Creates the command-line interface with the required services.
     *
     * @param productService service responsible for product operations
     * @param cartService    service responsible for shopping cart operations
     * @param orderService   service responsible for order processing
     */
    public StoreCLI(
        ProductService productService,
        CartService cartService,
        OrderService orderService
    ) {
        this.productService = productService;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    /**
     * Starts the command-line application and displays the main menu.
     * Continues running until the customer selects the exit option.
     * Handles runtime exceptions and displays their messages.
     */
    public void start() {
        boolean running = true;

        while (running) {
            displayMenu();
            int choice = readInt();

            try {
                switch (choice) {
                    case 1 -> displayProducts();
                    case 2 -> addProductToCart();
                    case 3 -> displayCart();
                    case 4 -> removeProductFromCart();
                    case 5 -> placeOrder();
                    case 6 -> clearCart();
                    case 7 -> running = false;
                    default -> System.out.println("Invalid menu option.");
                }
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }

        scanner.close();
    }

    private void displayMenu() {
        System.out.println("\n===== INTERNET SHOP =====");
        System.out.println("1. Display products");
        System.out.println("2. Add product to cart");
        System.out.println("3. Display cart");
        System.out.println("4. Remove product from cart");
        System.out.println("5. Place order");
        System.out.println("6. Clear cart");
        System.out.println("7. Exit");
        System.out.print("Choose option: ");
    }

    private void displayProducts() {
        List<ProductDTO> products = productService.getAllProducts();

        if (products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }

        products.forEach(product ->
            System.out.println(
                "ID: " + product.getId()
                    + " | Name: " + product.getName()
                    + " | Price: " + product.getPrice()
                    + " | Quantity: " + product.getQuantity()
            )
        );
    }

    private void addProductToCart() {
        System.out.print("Enter product ID: ");
        int productId = readInt();

        System.out.print("Enter quantity: ");
        int quantity = readInt();

        CartDTO cart = cartService.addProduct(
            CUSTOMER_ID,
            productId,
            quantity
        );

        System.out.println("Product added to cart.");
        System.out.println("Cart total: " + cart.getTotalPrice());
    }

    private void displayCart() {
        CartDTO cart = cartService.getCart(CUSTOMER_ID);

        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }

        cart.getItems().forEach(item -> {
            System.out.println("Product: " + item.getProductName());
            System.out.println("Quantity: " + item.getQuantity());
            System.out.println("Price: " + item.getUnitPrice());
            System.out.println("Total: " + item.getTotalPrice());
            System.out.println("-------------------------------");
        });

        System.out.println("CART TOTAL: " + cart.getTotalPrice());
    }

    private void removeProductFromCart() {
        CartDTO cart = cartService.getCart(CUSTOMER_ID);

        if (cart.isEmpty()) {
            System.out.println("Cart is empty. There are no products to remove.");
            return;
        }

        System.out.print("Enter product ID: ");
        int productId = readInt();

        cartService.removeProduct(CUSTOMER_ID, productId);

        System.out.println("Product removed from cart.");
    }

    private void placeOrder() {
        CartDTO cart = cartService.getCart(CUSTOMER_ID);

        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        System.out.print("Enter discount code (or press Enter to skip): ");
        String discountCode = scanner.nextLine();

        OrderDTO order = orderService.createOrder(
            CUSTOMER_ID,
            discountCode
        );

        System.out.println("Order placed successfully.");
        System.out.println("Order ID: " + order.getId());
        System.out.println("Order date: " + order.getOrderDate()
            .atZone(TimeConfig.ZONE_ID)
            .format(DATE_FORMATTER));
        System.out.println("Original price: " + order.getOriginalPrice());
        System.out.println("Discount: " + order.getDiscountAmount());
        System.out.println("Total price: " + order.getTotalPrice());
    }

    private void clearCart() {
        CartDTO cart = cartService.getCart(CUSTOMER_ID);

        if (cart.isEmpty()) {
            System.out.println("Cart is already empty.");
            return;
        }

        System.out.print("Are you sure you want to clear the cart? (yes/no): ");
        String confirmation = scanner.nextLine();

        if (confirmation.equalsIgnoreCase("yes")) {
            cartService.clearCart(CUSTOMER_ID);
            System.out.println("Cart cleared.");
        }
    }

    private int readInt() {
        while (!scanner.hasNextInt()) {
            scanner.nextLine();
            System.out.println("Please enter a valid number.");
        }

        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }
}
