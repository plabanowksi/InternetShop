package dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class ProductDTO {
    int id;
    String name;
    BigDecimal price;
    int quantity;
}