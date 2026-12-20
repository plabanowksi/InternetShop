package model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
public class Invoice {

    private final int id;
    private final String invoiceNumber;
    private final int orderId;
    private final String customerName;
    private final String customerEmail;
    private final List<InvoiceItem> items;
    private final BigDecimal originalPrice;
    private final String discountCode;
    private final BigDecimal discountAmount;
    private final BigDecimal totalPrice;
    private final LocalDateTime issueDate;

    public Invoice(
        int id,
        int orderId,
        String customerName,
        String customerEmail,
        List<InvoiceItem> items,
        BigDecimal originalPrice,
        String discountCode,
        BigDecimal discountAmount,
        BigDecimal totalPrice
    ) {
        this.id = id;
        this.invoiceNumber = "INV/" + id;
        this.orderId = orderId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.items = List.copyOf(items);
        this.originalPrice = originalPrice;
        this.discountCode = discountCode;
        this.discountAmount = discountAmount;
        this.totalPrice = totalPrice;
        this.issueDate = LocalDateTime.now();
    }
}