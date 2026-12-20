package repository.inmemory;

import model.Cart;
import repository.CartRepository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryCartRepository implements CartRepository {

    private final ConcurrentMap<Integer, Cart> carts = new ConcurrentHashMap<>();

    @Override
    public Optional<Cart> findCart(int customerId) {
        return Optional.ofNullable(carts.get(customerId));
    }

    @Override
    public void save(int customerId, Cart cart) {
        if (cart == null) {
            throw new IllegalArgumentException("Cart cannot be null.");
        }

        carts.put(customerId, cart);
    }
}