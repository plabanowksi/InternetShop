package mapper;

import dto.InvoiceDTO;
import dto.InvoiceItemDTO;
import model.Invoice;
import model.InvoiceItem;
import model.Order;

import java.util.List;

public final class InvoiceMapper {

    private InvoiceMapper() {}

    public static Invoice toInvoice(Order order, int invoiceId) {
        List<InvoiceItem> items = order.getItems()
            .stream()
            .map(item -> new InvoiceItem(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getProduct().getPrice(),
                item.getTotalPrice()
            ))
            .toList();

        return new Invoice(
            invoiceId,
            order.getId(),
            order.getCustomer().getFirstName() + " "
                + order.getCustomer().getLastName(),
            order.getCustomer().getEmail(),
            items,
            order.getOriginalPrice(),
            order.getDiscountCode() == null
                ? null
                : order.getDiscountCode().getCode(),
            order.getDiscountAmount(),
            order.getTotalPrice()
        );
    }

    public static InvoiceDTO toDTO(Invoice invoice) {
        List<InvoiceItemDTO> items = invoice.getItems()
            .stream()
            .map(InvoiceMapper::toItemDTO)
            .toList();

        return InvoiceDTO.builder()
            .id(invoice.getId())
            .invoiceNumber(invoice.getInvoiceNumber())
            .orderId(invoice.getOrderId())
            .customerName(invoice.getCustomerName())
            .customerEmail(invoice.getCustomerEmail())
            .items(items)
            .originalPrice(invoice.getOriginalPrice())
            .discountCode(invoice.getDiscountCode())
            .discountAmount(invoice.getDiscountAmount())
            .totalPrice(invoice.getTotalPrice())
            .issueDate(invoice.getIssueDate())
            .build();
    }

    private static InvoiceItemDTO toItemDTO(InvoiceItem item) {
        return InvoiceItemDTO.builder()
            .productId(item.getProductId())
            .productName(item.getProductName())
            .quantity(item.getQuantity())
            .unitPrice(item.getUnitPrice())
            .totalPrice(item.getTotalPrice())
            .build();
    }
}
