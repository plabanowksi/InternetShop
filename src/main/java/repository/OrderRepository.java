package repository;

import model.Order;

import java.util.Optional;

public interface OrderRepository {
    void save(Order order);
    void delete(Order order);
    Optional<Order> findById(int id);
}
