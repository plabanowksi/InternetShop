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
        if (product == null || quantity <= 0) {
            throw new InvalidCartItemException();
        }

        CartItem existingItem = items.stream()
            .filter(item -> item.getProduct().getId() == product.getId())
            .findFirst()
            .orElse(null);

        int newQuantity = quantity;

        if (existingItem != null) {
            newQuantity = Math.addExact(existingItem.getQuantity(), quantity);
        }

        if (newQuantity > product.getQuantity()) {
            throw new InsufficientStockException();
        }

        if (existingItem != null) {
            existingItem.increaseQuantity(quantity);
        } else {
            items.add(CartItem.of(product, quantity));
        }
    }

    public void removeProduct(int productId) {
        boolean removed = items.removeIf(
            item -> item.getProduct().getId() == productId
        );

        if (!removed) {
            throw new ProductNotFoundInCartException();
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
}