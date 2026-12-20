
package mapper;

import dto.OrderDTO;
import model.Order;

import java.util.List;

public final class OrderMapper {

    private OrderMapper() {}

    public static OrderDTO toDTO(Order order) {
        List<dto.CartItemDTO> items = order.getItems()
            .stream()
            .map(CartMapper::toCartItemDTO)
            .toList();

        return OrderDTO.builder()
            .id(order.getId())
            .customerId(order.getCustomer().getId())
            .customerName(
                order.getCustomer().getFirstName() + " "
                    + order.getCustomer().getLastName()
            )
            .items(items)
            .totalPrice(order.getTotalPrice())
            .orderDate(order.getOrderDate())
            .build();
    }
}
