package repository.inmemory;

import model.Customer;
import repository.CustomerRepository;

public class InMemoryCustomerRepository
    extends InMemoryRepository<Customer>
    implements CustomerRepository {

    public InMemoryCustomerRepository() {
        super(Customer::getId);
    }
}