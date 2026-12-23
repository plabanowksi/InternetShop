package model;

import enums.DiscountCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private final Customer customer = new Customer(1, "Jan", "Kowalski", "jan@example.com");

    @ParameterizedTest
    @CsvSource({
        "WELCOME10, 10.00, 89.99",
        "SAVE15,    15.00, 84.99",
        "SUMMER20,  20.00, 79.99"
    })
    void appliesDiscountRoundedToTwoDecimals(DiscountCode code, BigDecimal discount, BigDecimal total) {
        Order order = new Order(1, customer, cartWithOneProduct("99.99"), code);

        assertEquals(discount, order.getDiscountAmount());
        assertEquals(total, order.getTotalPrice());
    }

    @Test
    void keepsItemsAfterCartIsCleared() {
        Cart cart = cartWithOneProduct("10.00");
        Order order = new Order(1, customer, cart, null);

        cart.clearCart();

        assertEquals(1, order.getItems().size());
        assertEquals(new BigDecimal("10.00"), order.getTotalPrice());
    }

    @Test
    void rejectsMissingCustomerOrEmptyCart() {
        assertThrows(IllegalArgumentException.class,
            () -> new Order(1, null, cartWithOneProduct("1.00"), null));
        assertThrows(IllegalArgumentException.class,
            () -> new Order(1, customer, Cart.create(), null));
    }

    private Cart cartWithOneProduct(String price) {
        Cart cart = Cart.create();
        cart.addProduct(new Product(1, "Item", new BigDecimal(price), 10), 1);
        return cart;
    }
}
