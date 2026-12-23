package repository;

import model.Cart;
import java.util.Optional;

public interface CartRepository {
    Optional<Cart> findCart(int customerId);
    void save(int customerId, Cart cart);
}