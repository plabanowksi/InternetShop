package service.impl;

import dto.CustomerDTO;
import lombok.RequiredArgsConstructor;
import mapper.CustomerMapper;
import model.Customer;
import repository.CustomerRepository;
import service.CustomerService;
import util.IdGenerator;

@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public CustomerDTO createCustomer(CustomerDTO dto) {
        validateCustomer(dto);

        Customer customer = new Customer(
            IdGenerator.nextCustomerId(),
            dto.getFirstName(),
            dto.getLastName(),
            dto.getEmail()
        );

        customerRepository.save(customer);

        return CustomerMapper.toDTO(customer);
    }

    private void validateCustomer(CustomerDTO dto) {
        if (dto == null
            || dto.getFirstName() == null
            || dto.getFirstName().isBlank()
            || dto.getLastName() == null
            || dto.getLastName().isBlank()
            || dto.getEmail() == null
            || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("Invalid customer data.");
        }
    }
}
