package service.impl;

import dto.CartDTO;
import exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import mapper.CartMapper;
import model.Cart;
import model.Product;
import repository.CartRepository;
import repository.ProductRepository;
import service.CartService;

@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    @Override
    public CartDTO getCart() {
        return CartMapper.toDTO(getOrCreateCart());
    }

    @Override
    public CartDTO addProduct(int productId, int quantity) {
        Product product = productRepository.findById(productId)
            .orElseThrow(ProductNotFoundException::new);

        Cart cart = getOrCreateCart();
        cart.addProduct(product, quantity);
        cartRepository.save(cart);

        return CartMapper.toDTO(cart);
    }

    @Override
    public CartDTO removeProduct(int productId) {
        Cart cart = getOrCreateCart();
        cart.removeProduct(productId);
        cartRepository.save(cart);

        return CartMapper.toDTO(cart);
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
}
