package service.impl;

import dto.CartDTO;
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
    public CartDTO getCart(int customerId) {
        Cart cart = getOrCreateCart(customerId);
        return CartMapper.toDTO(cart);
    }

    @Override
    public CartDTO addProduct(int customerId, int productId, int quantity) {
        Product product = productRepository.findById(productId)
            .orElseThrow();

        Cart cart = getOrCreateCart(customerId);

        synchronized (cart) {
            cart.addProduct(product, quantity);
        }

        cartRepository.save(customerId, cart);

        return CartMapper.toDTO(cart);
    }

    @Override
    public CartDTO removeProduct(int customerId, int productId) {
        Cart cart = getOrCreateCart(customerId);

        synchronized (cart) {
            cart.removeProduct(productId);
        }

        cartRepository.save(customerId, cart);

        return CartMapper.toDTO(cart);
    }

    @Override
    public void clearCart(int customerId) {
        Cart cart = getOrCreateCart(customerId);

        synchronized (cart) {
            cart.clearCart();
        }

        cartRepository.save(customerId, cart);
    }

    private Cart getOrCreateCart(int customerId) {
        return cartRepository.findCart(customerId)
            .orElseGet(() -> {
                Cart cart = Cart.create();
                cartRepository.save(customerId, cart);
                return cart;
            });
    }
}