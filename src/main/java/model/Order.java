package model;

import enums.DiscountCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Order {

    private final int id;
    private final Customer customer;
    private final List<CartItem> items;
    private final BigDecimal originalPrice;
    private final DiscountCode discountCode;
    private final BigDecimal discountAmount;
    private final BigDecimal totalPrice;
    private final LocalDateTime orderDate;

    public Order(
        int id,
        Customer customer,
        Cart cart,
        DiscountCode discountCode
    ) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Cart cannot be empty");
        }

        this.id = id;
        this.customer = customer;
        this.items = new ArrayList<>(cart.getItems());
        this.originalPrice = cart.getTotalPrice();
        this.discountCode = discountCode;

        BigDecimal percentage = discountCode == null
            ? BigDecimal.ZERO
            : BigDecimal.valueOf(discountCode.getPercentage());

        this.discountAmount = originalPrice
            .multiply(percentage)
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        this.totalPrice = originalPrice.subtract(discountAmount);
        this.orderDate = LocalDateTime.now();
    }
}