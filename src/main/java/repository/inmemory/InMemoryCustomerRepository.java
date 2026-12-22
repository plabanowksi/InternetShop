package repository.inmemory;

import model.Customer;
import repository.CustomerRepository;

import java.util.Optional;

/**
 * In-memory implementation of CustomerRepository.
 * Stores customer data using the collection provided by
 * InMemoryRepository.
 */
public class InMemoryCustomerRepository
    extends InMemoryRepository<Customer>
    implements CustomerRepository {

    /**
     * Creates a customer repository using the customer's ID
     * as the unique identifier.
     */
    public InMemoryCustomerRepository() {
        super(Customer::getId);
    }

    /**
     * Retrieves a customer by their unique identifier.
     *
     * @param customerId unique customer identifier
     * @return Optional containing the customer if found,
     * or an empty Optional otherwise
     */
    @Override
    public Optional<Customer> findById(int customerId) {
        return entities.stream()
            .filter(customer -> customer.getId() == customerId)
            .findFirst();
    }
}