package repository.inmemory;

import model.Order;
import repository.OrderRepository;

public class InMemoryOrderRepository
    extends InMemoryRepository<Order>
    implements OrderRepository {

    public InMemoryOrderRepository() {
        super(Order::getId);
    }

    @Override
    public void delete(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null.");
        }

        super.delete(order.getId());
    }
}