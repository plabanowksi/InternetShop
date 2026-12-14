package model;

import exception.InvalidCartItemException;
import exception.InsufficientStockException;
import exception.ProductNotFoundInCartException;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor(staticName = "create")
public class Cart {
    private final List<CartItem> items = new ArrayList<>();

    public void addProduct(Product product, int quantity) {
        if (product == null) {
            throw new InvalidCartItemException(
                "Product cannot be null"
            );
        }

        if (quantity <= 0) {
            throw new InvalidCartItemException(
                "Quantity must be positive"
            );
        }

        if (quantity > product.getQuantity()) {
            throw new InsufficientStockException(
                "Not enough products in stock"
            );
        }

        items.stream()
            .filter(item -> item.getProduct().getId() == product.getId())
            .findFirst()
            .ifPresentOrElse(
                item -> {
                    int newQuantity = Math.addExact(
                        item.getQuantity(), quantity
                    );

                    if (newQuantity > product.getQuantity()) {
                        throw new InsufficientStockException(
                            "Not enough products in stock"
                        );
                    }

                    item.increaseQuantity(quantity);
                },
                () -> items.add(CartItem.of(product, quantity))
            );
    }

    public void removeProduct(int productId) {
        boolean removed = items.removeIf(
            item -> item.getProduct().getId() == productId
        );

        if (!removed) {
            throw new ProductNotFoundInCartException(
                "Product with ID " + productId + " not found in cart"
            );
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

        items.forEach(item -> {
            System.out.println("Product: " + item.getProduct().getName());
            System.out.println("Quantity: " + item.getQuantity());
            System.out.println("Price: " + item.getProduct().getPrice());
            System.out.println("Total: " + item.getTotalPrice());
            System.out.println("-------------------------------");
        });

        System.out.println("CART TOTAL: " + getTotalPrice());
    }
}
