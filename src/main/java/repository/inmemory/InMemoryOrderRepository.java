package repository.inmemory;

import model.Order;
import repository.OrderRepository;

import java.util.Optional;

/**
 * In-memory implementation of OrderRepository.
 * Stores order data using the collection provided by
 * InMemoryRepository.
 */
public class InMemoryOrderRepository
    extends InMemoryRepository<Order>
    implements OrderRepository {

    /**
     * Creates an order repository using the order ID
     * as the unique identifier.
     */
    public InMemoryOrderRepository() {
        super(Order::getId);
    }

    /**
     * Deletes an order from the repository.
     *
     * @param order order to delete
     * @throws IllegalArgumentException if the order is null
     *         or does not exist in the repository
     */
    @Override
    public void delete(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null.");
        }

        super.delete(order.getId());
    }

    /**
     * Retrieves an order by its unique identifier.
     *
     * @param orderId unique order identifier
     * @return Optional containing the order if found,
     *         or an empty Optional otherwise
     */
    @Override
    public Optional<Order> findById(int orderId) {
        return entities.stream()
            .filter(order -> order.getId() == orderId)
            .findFirst();
    }
}