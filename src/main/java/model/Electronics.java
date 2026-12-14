package model;

import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

@NoArgsConstructor
@ToString(callSuper = true)
public class Electronics extends Product {
    public Electronics(int id, String name, BigDecimal price, int quantity) {
        super(id, name, price, quantity);
    }
}