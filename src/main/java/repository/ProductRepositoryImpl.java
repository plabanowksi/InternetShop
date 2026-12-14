
package repository;

import model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductRepositoryImpl implements ProductRepository {

    private final List<Product> products = new ArrayList<>();

    @Override
    public void save(Product product) {
        products.add(product);
    }

    @Override
    public void delete(Product product) {
        products.remove(product);
    }

    @Override
    public void update(int id, Product product) {
        products.stream()
            .filter(existing -> existing.getId() == id)
            .findFirst()
            .ifPresent(existing -> {
                products.set(products.indexOf(existing), product);
            });
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(products);
    }

    @Override
    public Optional<Product> findById(int id) {
        return products.stream()
            .filter(product -> product.getId() == id)
            .findFirst();
    }

    @Override
    public boolean existsById(int id) {
        return products.stream()
            .anyMatch(product -> product.getId() == id);
    }
}
