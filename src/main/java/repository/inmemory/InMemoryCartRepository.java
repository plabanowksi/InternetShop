package repository.inmemory;

import model.Cart;
import repository.CartRepository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * In-memory implementation of CartRepository.
 * Stores shopping carts in a concurrent map, associating each cart
 * with a customer identifier.
 */
public class InMemoryCartRepository implements CartRepository {
    private final ConcurrentMap<Integer, Cart> carts = new ConcurrentHashMap<>();

    /**
     * Retrieves the shopping cart associated with the specified customer.
     *
     * @param customerId unique customer identifier
     * @return Optional containing the customer's cart,
     * or an empty Optional if no cart exists
     */
    @Override
    public Optional<Cart> findCart(int customerId) {
        return Optional.ofNullable(carts.get(customerId));
    }

    /**
     * Saves or replaces the shopping cart associated with a customer.
     *
     * @param customerId unique customer identifier
     * @param cart       shopping cart to save
     * @throws IllegalArgumentException if the cart is null
     */
    @Override
    public void save(int customerId, Cart cart) {
        if (cart == null) {
            throw new IllegalArgumentException("Cart cannot be null.");
        }

        carts.put(customerId, cart);
    }
}