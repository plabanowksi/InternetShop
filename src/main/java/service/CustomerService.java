package service;

import dto.CustomerDTO;

public interface CustomerService {
    CustomerDTO createCustomer(CustomerDTO dto);
}