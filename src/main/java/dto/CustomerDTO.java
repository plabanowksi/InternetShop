package dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CustomerDTO {
    int id;
    String firstName;
    String lastName;
    String email;
}