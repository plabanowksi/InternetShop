
package repository;

import model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    void save(Product product);

    void delete(Product product);

    void update(int id, Product product);

    List<Product> findAll();

    Optional<Product> findById(int id);

    boolean existsById(int id);
}
