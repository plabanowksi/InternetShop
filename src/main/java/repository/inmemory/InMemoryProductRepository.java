package repository.inmemory;

import exception.ProductAlreadyExistsException;
import model.Product;
import repository.ProductRepository;

public class InMemoryProductRepository
    extends InMemoryRepository<Product>
    implements ProductRepository {

    public InMemoryProductRepository() {
        super(Product::getId);
    }

    @Override
    public void save(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }

        if (existsById(product.getId())) {
            throw new ProductAlreadyExistsException();
        }

        super.save(product);
    }
}