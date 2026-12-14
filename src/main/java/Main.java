import manager.ProductManager;
import model.*;
import processor.OrderProcessor;
import repository.ProductRepository;
import repository.ProductRepositoryImpl;

import java.math.BigDecimal;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        ProductRepository productRepository = new ProductRepositoryImpl();
        ProductManager productManager = new ProductManager(productRepository);
        Cart cart = Cart.create();
        initProducts(productManager);
        Customer customer = initCustomer();
        OrderProcessor orderProcessor = new OrderProcessor(productRepository);
        boolean running = true;

        while (running) {
            displayMenu();
            System.out.println("Choose one of options:");
            int choice;
            int productId;

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        productManager.getAllProducts().forEach(System.out::println);
                        break;

                    case 2:
                        System.out.println("Please type product ID:");
                        productId = readInt(scanner);
                        System.out.println(productManager.getProductById(productId));
                        break;

                    case 3:
                        System.out.println("Please type product ID:");
                        productId = readInt(scanner);
                        Product productAdd = productManager.getProductById(productId);
                        System.out.println("Please enter quantity:");
                        int quantity = readInt(scanner);

                        cart.addProduct(productAdd, quantity);
                        System.out.println("Product with ID " + productId + " was successfully added.");
                        break;

                    case 4:
                        System.out.println("Please type product ID to remove it from your cart:");
                        productId = readInt(scanner);
                        cart.removeProduct(productId);
                        //pytanie - czy jesli zaloze ze usuwa wszystkie produkty o tym id, a nie zmniejsza ilosci to jest okej?
                        System.out.println("Product with ID " + productId + " was successfully removed.");
                        break;

                    case 5:
                        cart.displayCart();
                        break;

                    case 6:
                        if (cart.isEmpty()) {
                            System.out.println("Your cart is empty. Add products before placing an order.");
                            break;
                        }
                        //pytanie czy mamy inicjalizować klienta przed, czy moze pobrać dane klienta po całej akcji, przed finalizacją
                        //ja zakładam że użytkownik ma już konto, dlatego tworze na te potrzeby INIT CUSTOMEr
                        //pytanie - bo task 8 zakłada na ogarnienie czasu - co to znaczy? bo w Order, mam juz niby localdatetime.now - wiec to załatwia sprawe taska
                        System.out.println("Your order:");
                        cart.displayCart();
                        System.out.println("Total price: " + cart.getTotalPrice());
                        orderProcessor.processOrder(cart, customer);
                        System.out.println("Order successfully placed!");
                        break;

                    case 0:
                        running = false;
                        System.out.println("End of program.");
                        break;
                    default:
                        System.out.println("Invalid option. Try again.");
                }
            } catch (RuntimeException e){
                System.out.println("Error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\n================================");
        System.out.println("       ELECTRONICS STORE");
        System.out.println("================================");
        System.out.println("1. Display all products");
        System.out.println("2. Search product by ID");
        System.out.println("3. Add product to cart");
        System.out.println("4. Remove product from cart");
        System.out.println("5. Display cart");
        System.out.println("6. Place order");
        System.out.println("0. Exit");
        System.out.println("================================");
    }

    private static int readInt(Scanner scanner) {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static void initProducts(ProductManager productManager) {

        productManager.addProduct(new Computer(1, "Gaming Laptop", new BigDecimal("5999.99"), 10, "i5 9600", 16, 512));
        productManager.addProduct(new Computer(2, "Office Laptop", new BigDecimal("3999.99"), 15, "i5 9600", 16, 512));
        productManager.addProduct(new Computer(3, "Workstation Laptop", new BigDecimal("8999.99"), 5, "i5 9600", 16, 512));

        productManager.addProduct(new Smartphone(4, "iPhone 16", new BigDecimal("3999.99"), 12, "black", 6000, 128));
        productManager.addProduct(new Smartphone(5, "Samsung Galaxy S25", new BigDecimal("3499.99"), 20, "red", 7000, 64));
        productManager.addProduct(new Smartphone(6, "Samsung Galaxy S25", new BigDecimal("2999.99"), 8, "white", 7500, 128));

        productManager.addProduct(new Electronics(7, "Wireless Headphones", new BigDecimal("499.99"), 30));
        productManager.addProduct(new Electronics(8, "Bluetooth Speaker", new BigDecimal("299.99"), 25));
        productManager.addProduct(new Electronics(9, "Smart Watch", new BigDecimal("799.99"), 18));
    }

    private static Customer initCustomer(){
        return new Customer(1, "pawel", "nowak", "nowak@gmail.com");
    }
}
