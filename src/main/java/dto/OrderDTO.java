package dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Value
@Builder
public class OrderDTO {
    int id;
    int customerId;
    String customerName;
    List<CartItemDTO> items;
    BigDecimal totalPrice;
    LocalDateTime orderDate;
}