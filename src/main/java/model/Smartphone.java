package model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@Getter
@ToString(callSuper = true)
public class Smartphone extends Product {
    private String color;
    private int batteryCapacity;
    private int storage;
    private List<String> accessories;

    public Smartphone(int id, String name, BigDecimal price, int quantity,
                      String color, int batteryCapacity, int storage) {
        super(id, name, price, quantity);

        this.color = color;
        this.batteryCapacity = batteryCapacity;
        this.storage = storage;
        this.accessories = new ArrayList<>();
    }

    public void selectColor(String color) {
        this.color = color;
    }

    public void selectBatteryCapacity(int batteryCapacity) {
        this.batteryCapacity = batteryCapacity;
    }

    public void addAccessory(String accessory) {
        accessories.add(accessory);
    }

    public void removeAccessory(String accessory) {
        accessories.remove(accessory);
    }
}