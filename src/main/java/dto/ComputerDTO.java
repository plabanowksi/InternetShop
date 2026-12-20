package dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class ComputerDTO {
    int id;
    String name;
    BigDecimal price;
    int quantity;
    String processor;
    int ram;
    int storage;
}