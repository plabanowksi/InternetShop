package model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Computer extends Product {
    private String processor;
    private int ram;
    private int storage;

    public Computer(int id, String name, BigDecimal price, int quantity,
                    String processor, int ram, int storage) {

        super(id, name, price, quantity);

        this.processor = processor;
        this.ram = ram;
        this.storage = storage;
    }

    public void configureComputer(String processor, int ram, int storage) {
        this.processor = processor;
        this.ram = ram;
        this.storage = storage;
    }
}