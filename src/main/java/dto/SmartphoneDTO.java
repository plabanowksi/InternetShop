package dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

@Value
@Builder
public class SmartphoneDTO {
    int id;
    String name;
    BigDecimal price;
    int quantity;
    String color;
    int batteryCapacity;
    int storage;
    List<String> accessories;
}