
package model;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class CartItem {

    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        this.product = product;
        this.quantity = quantity;
    }

    public void increaseQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        this.quantity += quantity;
    }

    public BigDecimal getTotalPrice() {
        return product.getPrice().multiply(
            BigDecimal.valueOf(quantity)
        );
    }
}
