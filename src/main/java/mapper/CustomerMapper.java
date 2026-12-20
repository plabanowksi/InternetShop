
package mapper;

import dto.CustomerDTO;
import model.Customer;

public final class CustomerMapper {

    private CustomerMapper() {}

    public static CustomerDTO toDTO(Customer customer) {
        return CustomerDTO.builder()
            .id(customer.getId())
            .firstName(customer.getFirstName())
            .lastName(customer.getLastName())
            .email(customer.getEmail())
            .build();
    }
}
