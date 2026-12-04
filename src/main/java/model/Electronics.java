package model;

import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor
public class Electronics extends Product {

    public Electronics(int id, String name, BigDecimal price, int quantity) {
        super(id, name, price, quantity);
    }
}