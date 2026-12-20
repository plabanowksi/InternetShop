package model;

import exception.InvalidCartItemException;
import lombok.Getter;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CartItem {
    private final Product product;
    private int quantity;

    public static CartItem of(Product product, int quantity) {
        if (product == null || quantity <= 0) {
            throw new InvalidCartItemException();
        }

        return new CartItem(product, quantity);
    }

    public void increaseQuantity(int quantity) {
        if (quantity <= 0) {
            throw new InvalidCartItemException();
        }

        this.quantity = Math.addExact(this.quantity, quantity);
    }

    public BigDecimal getTotalPrice() {
        return product.getPrice().multiply(
            BigDecimal.valueOf(quantity)
        );
    }
}