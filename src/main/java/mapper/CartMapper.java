
package mapper;

import dto.CartDTO;
import dto.CartItemDTO;
import model.Cart;
import model.CartItem;

import java.util.List;

public final class CartMapper {

    private CartMapper() {}

    public static CartDTO toDTO(Cart cart) {
        List<CartItemDTO> items = cart.getItems()
            .stream()
            .map(CartMapper::toCartItemDTO)
            .toList();

        return CartDTO.builder()
            .items(items)
            .totalPrice(cart.getTotalPrice())
            .empty(cart.isEmpty())
            .build();
    }

    public static CartItemDTO toCartItemDTO(CartItem item) {
        return CartItemDTO.builder()
            .productId(item.getProduct().getId())
            .productName(item.getProduct().getName())
            .quantity(item.getQuantity())
            .unitPrice(item.getProduct().getPrice())
            .totalPrice(item.getTotalPrice())
            .build();
    }
}
