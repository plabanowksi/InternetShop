package model;

import exception.InsufficientStockException;
import exception.InvalidCartItemException;
import exception.ProductNotFoundInCartException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CartTest {

    private final Cart cart = Cart.create();
    private final Product mouse = new Product(1, "Mouse", new BigDecimal("10.50"), 5);

    @Test
    void addingSameProductTwiceMergesQuantities() {
        cart.addProduct(mouse, 2);
        cart.addProduct(mouse, 3);

        assertEquals(1, cart.getItems().size());
        assertEquals(5, cart.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("52.50"), cart.getTotalPrice());
    }

    @Test
    void rejectsTotalQuantityAboveStockAndKeepsCartUnchanged() {
        cart.addProduct(mouse, 4);

        assertThrows(InsufficientStockException.class, () -> cart.addProduct(mouse, 2));
        assertEquals(4, cart.getItems().get(0).getQuantity());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveQuantity(int quantity) {
        assertThrows(InvalidCartItemException.class, () -> cart.addProduct(mouse, quantity));
        assertTrue(cart.isEmpty());
    }

    @Test
    void rejectsNullProduct() {
        assertThrows(InvalidCartItemException.class, () -> cart.addProduct(null, 1));
    }

    @Test
    void removesProduct() {
        cart.addProduct(mouse, 1);
        cart.removeProduct(1);

        assertTrue(cart.isEmpty());
        assertEquals(BigDecimal.ZERO, cart.getTotalPrice());
    }

    @Test
    void removingMissingProductFails() {
        assertThrows(ProductNotFoundInCartException.class, () -> cart.removeProduct(99));
    }
}
