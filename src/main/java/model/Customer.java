package model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class Customer {
    private final int id;
    private String firstName;
    private String lastName;
    private String email;
}
