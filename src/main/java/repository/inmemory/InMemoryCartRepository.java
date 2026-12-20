package repository.inmemory;

import model.Cart;
import repository.CartRepository;

import java.util.Optional;

public class InMemoryCartRepository implements CartRepository {

    private Cart cart;

    @Override
    public Optional<Cart> findCart() {
        return Optional.ofNullable(cart);
    }

    @Override
    public void save(Cart cart) {
        if (cart == null) {
            throw new IllegalArgumentException("Cart cannot be null.");
        }

        this.cart = cart;
    }
}