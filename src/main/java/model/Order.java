package model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Order {
    private final int id;
    private final Customer customer;
    private final List<CartItem> items;
    private final BigDecimal totalPrice;
    private final LocalDateTime orderDate;

    public Order(int id, Customer customer, Cart cart) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Cart cannot be empty");
        }

        this.id = id;
        this.customer = customer;
        this.items = new ArrayList<>(cart.getItems());
        this.totalPrice = cart.getTotalPrice();
        this.orderDate = LocalDateTime.now();
    }
}
