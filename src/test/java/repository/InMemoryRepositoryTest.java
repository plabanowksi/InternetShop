package repository;

import model.Product;
import org.junit.jupiter.api.Test;
import repository.inmemory.InMemoryProductRepository;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest {

    private final ProductRepository repository = new InMemoryProductRepository();

    @Test
    void rejectsDuplicateId() {
        repository.save(product(1, "A"));

        assertThrows(IllegalArgumentException.class, () -> repository.save(product(1, "B")));
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void updateChangesStoredProduct() {
        repository.save(product(1, "Old"));

        repository.update(1, product(1, "New"));

        assertEquals("New", repository.findById(1).orElseThrow().getName());
    }

    @Test
    void updateOfUnknownProductFails() {
        assertThrows(IllegalArgumentException.class, () -> repository.update(5, product(5, "X")));
    }

    @Test
    void findAllCannotBeModified() {
        assertThrows(UnsupportedOperationException.class,
            () -> repository.findAll().add(product(2, "B")));
    }

    private Product product(int id, String name) {
        return new Product(id, name, BigDecimal.TEN, 1);
    }
}
