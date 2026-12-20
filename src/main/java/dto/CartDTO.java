package dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

@Value
@Builder
public class CartDTO {
    List<CartItemDTO> items;
    BigDecimal totalPrice;
    boolean empty;
}