package service.impl;

import dto.CustomerDTO;
import lombok.RequiredArgsConstructor;
import mapper.CustomerMapper;
import model.Customer;
import repository.CustomerRepository;
import service.CustomerService;
import util.IdGenerator;

/**
 * Implements customer management operations.
 * Handles customer creation, data validation and conversion
 * between Customer entities and CustomerDTO objects.
 */
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    /**
     * Creates and saves a new customer based on the provided DTO.
     *
     * @param dto customer data
     * @return DTO representing the created customer
     * @throws IllegalArgumentException if the provided customer data is invalid
     */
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

    /**
     * Validates the required customer data.
     *
     * @param dto customer data to validate
     * @throws IllegalArgumentException if the DTO or any required field
     *                                  is null or blank
     */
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