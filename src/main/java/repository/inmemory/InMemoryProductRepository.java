package repository.inmemory;

import model.Product;
import repository.ProductRepository;

import java.util.List;
import java.util.Optional;

/**
 * In-memory implementation of ProductRepository.
 * Provides synchronized operations for managing products
 * stored in the collection inherited from InMemoryRepository.
 */
public class InMemoryProductRepository
    extends InMemoryRepository<Product>
    implements ProductRepository {

    /**
     * Creates a product repository using the product ID
     * as the unique identifier.
     */
    public InMemoryProductRepository() {
        super(Product::getId);
    }

    /**
     * Saves a new product in the repository.
     *
     * @param product product to save
     * @throws IllegalArgumentException if the product is null
     *         or a product with the same ID already exists
     */
    @Override
    public synchronized void save(Product product) {
        super.save(product);
    }

    /**
     * Updates the name, price and quantity of an existing product.
     *
     * @param id unique identifier of the product to update
     * @param product product containing the updated values
     * @throws IllegalArgumentException if the product is null
     *         or no product with the specified ID exists
     */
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

    /**
     * Retrieves all products stored in the repository.
     *
     * @return an unmodifiable copy of the product list
     */
    @Override
    public synchronized List<Product> findAll() {
        return List.copyOf(entities);
    }

    /**
     * Retrieves a product by its unique identifier.
     *
     * @param id unique product identifier
     * @return Optional containing the product if found,
     *         or an empty Optional otherwise
     */
    @Override
    public synchronized Optional<Product> findById(int id) {
        return entities.stream()
            .filter(product -> product.getId() == id)
            .findFirst();
    }

    /**
     * Checks whether a product with the specified identifier exists.
     *
     * @param id unique product identifier
     * @return true if the product exists, false otherwise
     */
    @Override
    public synchronized boolean existsById(int id) {
        return super.existsById(id);
    }
}