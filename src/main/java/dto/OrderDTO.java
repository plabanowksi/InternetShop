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
    List<CartItemDTO> items;
    BigDecimal originalPrice;
    String discountCode;
    BigDecimal discountAmount;
    BigDecimal totalPrice;
    LocalDateTime orderDate;
}