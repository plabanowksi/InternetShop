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

    public void processOrder(Cart cart, Customer customer) {

        validateOrder(cart, customer);

        List<CartItem> cartItems = new ArrayList<>(cart.getItems());

        Map<Integer, Product> productsToUpdate = new HashMap<>();
        Map<Integer, Integer> oldQuantities = new HashMap<>();

        for (CartItem item : cartItems) {

            int productId = item.getProduct().getId();

            Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                    new ProductNotFoundException(
                        "Product not found: " + productId
                    )
                );

            if (product.getQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(
                    "Not enough stock for product: " + productId
                );
            }

            productsToUpdate.put(productId, product);
            oldQuantities.put(productId, product.getQuantity());
        }

        try {
            for (CartItem item : cartItems) {

                Product product = productsToUpdate.get(
                    item.getProduct().getId()
                );

                int newQuantity =
                    product.getQuantity() - item.getQuantity();

                product.setQuantity(newQuantity);

                productRepository.update(product.getId(), product);
            }

           new Order(
                ORDER_ID.getAndIncrement(),
                customer,
                cart
            );
            cart.clearCart();

        } catch (Exception e) {
            for (Map.Entry<Integer, Integer> entry : oldQuantities.entrySet()) {

                try {
                    int productId = entry.getKey();
                    int oldQuantity = entry.getValue();

                    Product product = productRepository.findById(productId)
                        .orElseThrow(() ->
                            new ProductNotFoundException(
                                "Cannot rollback product: " + productId
                            )
                        );

                    product.setQuantity(oldQuantity);

                    productRepository.update(productId, product);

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

    private void validateOrder(Cart cart, Customer customer) {

        if (cart == null) {
            throw new OrderProcessingException(
                "Cart cannot be null"
            );
        }

        if (customer == null) {
            throw new OrderProcessingException(
                "Customer cannot be null"
            );
        }

        if (cart.isEmpty()) {
            throw new OrderProcessingException(
                "Cart is empty"
            );
        }
    }
}
