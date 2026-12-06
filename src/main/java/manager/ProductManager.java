package manager;

import model.Product;
import java.util.ArrayList;
import java.util.List;

public class ProductManager {
    private final List<Product> products = new ArrayList<>();

    public void addProduct(Product product){
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null!");
        }

        if (getProductById(product.getId()) != null) {
            throw new IllegalArgumentException("Product with this ID already exists!");
        }

        products.add(product);
    } public void removeProduct(int id) {
        Product product = getProductById(id);

        if (product == null) {
            throw new IllegalArgumentException("Product not found!");
        }

        products.remove(product);
    }

    public void updateProduct(int id, Product updatedProduct) {
        if (updatedProduct == null) {
            throw new IllegalArgumentException("Product cannot be null!");
        }

        Product existingProduct = getProductById(id);

        if (existingProduct == null) {
            throw new IllegalArgumentException("Product not found!");
        }

        if (id != updatedProduct.getId()
            && getProductById(updatedProduct.getId()) != null) {
            throw new IllegalArgumentException("New ID already exists!");
        }

        int index = products.indexOf(existingProduct);
        products.set(index, updatedProduct);
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public Product getProductById(int id) {
        return products.stream()
            .filter(product -> product.getId() == id)
            .findFirst()
            .orElse(null);
    }
}