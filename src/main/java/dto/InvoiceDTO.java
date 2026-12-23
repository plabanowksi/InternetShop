package dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Value
@Builder
public class InvoiceDTO {
    int id;
    String invoiceNumber;
    int orderId;
    String customerName;
    String customerEmail;
    List<InvoiceItemDTO> items;
    BigDecimal originalPrice;
    String discountCode;
    BigDecimal discountAmount;
    BigDecimal totalPrice;
    Instant issueDate;
}