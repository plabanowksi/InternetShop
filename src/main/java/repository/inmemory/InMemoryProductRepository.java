package repository.inmemory;

import model.Product;
import repository.ProductRepository;

import java.util.List;
import java.util.Optional;

public class InMemoryProductRepository
    extends InMemoryRepository<Product>
    implements ProductRepository {

    public InMemoryProductRepository() {
        super(Product::getId);
    }

    @Override
    public synchronized void save(Product product) {
        super.save(product);
    }

    @Override
    public synchronized void update(int id, Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }

        Product existingProduct = findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found."));

        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setQuantity(product.getQuantity());
    }

    @Override
    public synchronized List<Product> findAll() {
        return List.copyOf(entities);
    }

    @Override
    public synchronized Optional<Product> findById(int id) {
        return entities.stream()
            .filter(product -> product.getId() == id)
            .findFirst();
    }

    @Override
    public synchronized boolean existsById(int id) {
        return super.existsById(id);
    }
}