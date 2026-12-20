package repository;

import model.Cart;
import java.util.Optional;

public interface CartRepository {
    Optional<Cart> findCart();
    void save(Cart cart);
}
