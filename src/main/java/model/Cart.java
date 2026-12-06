
package model;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Cart {

    private final List<CartItem> items = new ArrayList<>();

    public void addProduct(Product product, int quantity) {

        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        if (quantity > product.getQuantity()) {
            throw new IllegalArgumentException("Not enough products in stock");
        }

        for (CartItem item : items) {
            if (item.getProduct().getId() == product.getId()) {

                if (item.getQuantity() + quantity > product.getQuantity()) {
                    throw new IllegalArgumentException(
                        "Not enough products in stock"
                    );
                }

                item.increaseQuantity(quantity);
                return;
            }
        }

        items.add(new CartItem(product, quantity));
    }

    public void removeProduct(int productId) {
        boolean removed = items.removeIf(
            item -> item.getProduct().getId() == productId
        );

        if (!removed) {
            throw new IllegalArgumentException("Product not found in cart");
        }
    }

    public void clearCart() {
        items.clear();
    }

    public BigDecimal getTotalPrice() {
        return items.stream()
            .map(CartItem::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void displayCart() {

        if (items.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }

        for (CartItem item : items) {
            System.out.println("Product: " + item.getProduct().getName());
            System.out.println("Quantity: " + item.getQuantity());
            System.out.println("Price: " + item.getProduct().getPrice());
            System.out.println("Total: " + item.getTotalPrice());
            System.out.println("-------------------------------");
        }

        System.out.println("CART TOTAL: " + getTotalPrice());
    }
}
