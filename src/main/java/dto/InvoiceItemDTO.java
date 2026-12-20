package dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class InvoiceItemDTO {
    int productId;
    String productName;
    int quantity;
    BigDecimal unitPrice;
    BigDecimal totalPrice;
}
