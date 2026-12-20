package service.impl;

import dto.CartDTO;
import dto.CartItemDTO;
import exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import model.Cart;
import model.CartItem;
import model.Product;
import repository.CartRepository;
import repository.ProductRepository;
import service.CartService;

import java.util.List;

@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    @Override
    public CartDTO getCart() {
        return mapToDTO(getOrCreateCart());
    }

    @Override
    public CartDTO addProduct(int productId, int quantity) {
        Cart cart = getOrCreateCart();

        Product product = productRepository.findById(productId)
            .orElseThrow(ProductNotFoundException::new);

        cart.addProduct(product, quantity);
        cartRepository.save(cart);

        return mapToDTO(cart);
    }

    @Override
    public CartDTO removeProduct(int productId) {
        Cart cart = getOrCreateCart();

        cart.removeProduct(productId);
        cartRepository.save(cart);

        return mapToDTO(cart);
    }

    @Override
    public void clearCart() {
        Cart cart = getOrCreateCart();

        cart.clearCart();
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart() {
        return cartRepository.findCart()
            .orElseGet(() -> {
                Cart cart = Cart.create();
                cartRepository.save(cart);
                return cart;
            });
    }

    private CartDTO mapToDTO(Cart cart) {
        List<CartItemDTO> items = cart.getItems()
            .stream()
            .map(this::mapItemToDTO)
            .toList();

        return CartDTO.builder()
            .items(items)
            .totalPrice(cart.getTotalPrice())
            .empty(cart.isEmpty())
            .build();
    }

    private CartItemDTO mapItemToDTO(CartItem item) {
        Product product = item.getProduct();

        return CartItemDTO.builder()
            .productId(product.getId())
            .productName(product.getName())
            .quantity(item.getQuantity())
            .unitPrice(product.getPrice())
            .totalPrice(item.getTotalPrice())
            .build();
    }
}