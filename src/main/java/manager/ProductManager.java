package manager;

import exception.InvalidProductException;
import exception.ProductAlreadyExistsException;
import exception.ProductNotFoundException;
import model.Product;
import repository.ProductRepository;
import java.util.List;

public class ProductManager {

    private final ProductRepository productRepository;

    public ProductManager(ProductRepository productRepository) {
        if (productRepository == null) {
            throw new IllegalArgumentException(
                "Repository cannot be null!"
            );
        }

        this.productRepository = productRepository;
    }

    public void addProduct(Product product) {
        if (product == null) {
            throw new InvalidProductException(
                "Product cannot be null!"
            );
        }

        if (productRepository.existsById(product.getId())) {
            throw new ProductAlreadyExistsException(
                "Product with ID " + product.getId() + " already exists!"
            );
        }

        productRepository.save(product);
    }

    public void removeProduct(int id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(
                "Product with ID " + id + " not found!"
            ));

        productRepository.delete(product);
    }

    public void updateProduct(int id, Product updatedProduct) {
        if (updatedProduct == null) {
            throw new InvalidProductException(
                "Product cannot be null!"
            );
        }

        productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(
                "Product with ID " + id + " not found!"
            ));

        if (id != updatedProduct.getId()
            && productRepository.existsById(updatedProduct.getId())) {
            throw new ProductAlreadyExistsException(
                "Product with ID " + updatedProduct.getId()
                    + " already exists!"
            );
        }

        productRepository.update(id, updatedProduct);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(int id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(
                "Product with ID " + id + " not found!"
            ));
    }
}
