package service;

import dto.CustomerDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import repository.inmemory.InMemoryCustomerRepository;
import service.impl.CustomerServiceImpl;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceImplTest {

    private final InMemoryCustomerRepository repository = new InMemoryCustomerRepository();
    private final CustomerService service = new CustomerServiceImpl(repository);

    @Test
    void createsAndSavesCustomer() {
        CustomerDTO created = service.createCustomer(dto("Jan", "Kowalski", "jan@example.com"));

        assertEquals("Jan", created.getFirstName());
        assertEquals("Kowalski", created.getLastName());
        assertEquals("jan@example.com", created.getEmail());
        assertEquals("jan@example.com",
            repository.findById(created.getId()).orElseThrow().getEmail());
    }

    @Test
    void assignsDifferentIds() {
        CustomerDTO first = service.createCustomer(dto("A", "B", "a@b.pl"));
        CustomerDTO second = service.createCustomer(dto("C", "D", "c@d.pl"));

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void rejectsNullDto() {
        assertThrows(IllegalArgumentException.class, () -> service.createCustomer(null));
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {
        "null, Kowalski, jan@example.com",
        "' ',  Kowalski, jan@example.com",
        "Jan,  null,     jan@example.com",
        "Jan,  ' ',      jan@example.com",
        "Jan,  Kowalski, null",
        "Jan,  Kowalski, ' '"
    })
    void rejectsMissingOrBlankFields(String firstName, String lastName, String email) {
        assertThrows(IllegalArgumentException.class,
            () -> service.createCustomer(dto(firstName, lastName, email)));
    }

    private CustomerDTO dto(String firstName, String lastName, String email) {
        return CustomerDTO.builder()
            .firstName(firstName).lastName(lastName).email(email).build();
    }
}
