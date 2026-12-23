package mapper;

import dto.OrderDTO;
import model.Order;

public final class OrderMapper {

    private OrderMapper() {}

    public static OrderDTO toDTO(Order order) {
        return OrderDTO.builder()
            .id(order.getId())
            .customerId(order.getCustomer().getId())
            .items(order.getItems()
                .stream()
                .map(CartMapper::toCartItemDTO)
                .toList())
            .originalPrice(order.getOriginalPrice())
            .discountCode(order.getDiscountCode() == null
                ? null
                : order.getDiscountCode().getCode())
            .discountAmount(order.getDiscountAmount())
            .totalPrice(order.getTotalPrice())
            .orderDate(order.getOrderDate())
            .build();
    }
}