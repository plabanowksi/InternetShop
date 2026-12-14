package processor;

import exception.InsufficientStockException;
import exception.OrderProcessingException;
import exception.ProductNotFoundException;
import model.Cart;
import model.CartItem;
import model.Customer;
import model.Order;
import model.Product;
import repository.ProductRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderProcessor {

    private static final AtomicInteger ORDER_ID = new AtomicInteger(1);
    private final ProductRepository productRepository;

    public OrderProcessor(ProductRepository productRepository) {
        if (productRepository == null) {
            throw new IllegalArgumentException(
                "Product repository cannot be null"
            );
        }

        this.productRepository = productRepository;
    }

    public Order processOrder(Cart cart, Customer customer) {

        if (cart == null) {
            throw new OrderProcessingException("Cart cannot be null");
        }

        if (customer == null) {
            throw new OrderProcessingException("Customer cannot be null");
        }

        if (cart.isEmpty()) {
            throw new OrderProcessingException("Cart is empty");
        }

        List<Product> productsToUpdate = new ArrayList<>();
        Map<Integer, Integer> oldQuantities = new HashMap<>();

        for (CartItem item : cart.getItems()) {
            Product product = productRepository.findById(
                item.getProduct().getId()
            ).orElseThrow(() ->
                new ProductNotFoundException(
                    "Product not found: " + item.getProduct().getId()
                )
            );

            if (product.getQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(
                    "Not enough stock for product: " + product.getId()
                );
            }

            productsToUpdate.add(product);
            oldQuantities.put(product.getId(), product.getQuantity());
        }

        List<CartItem> orderedItems = new ArrayList<>();

        for (CartItem item : cart.getItems()) {
            orderedItems.add(
                CartItem.of(item.getProduct(), item.getQuantity())
            );
        }

        BigDecimal totalPrice = cart.getTotalPrice();

        try {
            for (int i = 0; i < productsToUpdate.size(); i++) {
                Product product = productsToUpdate.get(i);
                CartItem item = cart.getItems().get(i);

                int newQuantity = product.getQuantity() - item.getQuantity();

                product.setQuantity(newQuantity);

                productRepository.update(product.getId(), product);
            }

            Order order = new Order(
                ORDER_ID.getAndIncrement(),
                customer,
                cart
            );
            generateInvoice(order);
            cart.clearCart();

            return order;
        } catch (Exception e) {
            for (Product product : productsToUpdate) {
                try {
                    int oldQuantity = oldQuantities.get(product.getId());

                    Product currentProduct = productRepository
                        .findById(product.getId())
                        .orElse(product);

                    currentProduct.setQuantity(oldQuantity);

                    productRepository.update(
                        currentProduct.getId(),
                        currentProduct
                    );

                } catch (Exception rollbackException) {
                    e.addSuppressed(rollbackException);
                }
            }

            if (e instanceof OrderProcessingException) {
                throw (OrderProcessingException) e;
            }

            throw new OrderProcessingException(
                "Failed to process order",
                e
            );
        }
    }

    public void generateInvoice(Order order) {

        if (order == null) {
            throw new OrderProcessingException(
                "Cannot generate invoice for null order"
            );
        }

        StringBuilder invoice = new StringBuilder();

        invoice.append("========== INVOICE ==========\n");
        invoice.append("Order ID: ").append(order.getId()).append("\n");
        invoice.append("Order date: ").append(order.getOrderDate()).append("\n");
        invoice.append("Customer: ").append(order.getCustomer()).append("\n");
        invoice.append("-----------------------------\n");

        for (CartItem item : order.getItems()) {

            Product product = item.getProduct();

            invoice.append("Product: ")
                .append(product.getName())
                .append("\n");

            invoice.append("Quantity: ")
                .append(item.getQuantity())
                .append("\n");

            invoice.append("Unit price: ")
                .append(product.getPrice())
                .append("\n");

            invoice.append("Total: ")
                .append(item.getTotalPrice())
                .append("\n");

            invoice.append("-----------------------------\n");
        }

        invoice.append("TOTAL PRICE: ")
            .append(order.getTotalPrice())
            .append("\n");

        invoice.append("=============================\n");

        try {
            Path invoiceDirectory = Path.of("invoices");

            Files.createDirectories(invoiceDirectory);

            Path invoiceFile = invoiceDirectory.resolve(
                "invoice-" + order.getId() + ".txt"
            );

            Files.writeString(invoiceFile, invoice.toString());

            System.out.println("Invoice generated: " + invoiceFile);

        } catch (IOException e) {
            throw new OrderProcessingException(
                "Could not generate invoice",
                e
            );
        }
    }
}
