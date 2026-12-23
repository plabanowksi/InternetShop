package service.impl;

import dto.CartDTO;
import lombok.RequiredArgsConstructor;
import mapper.CartMapper;
import model.Cart;
import model.Product;
import repository.CartRepository;
import repository.ProductRepository;
import service.CartService;

/**
 * Implements shopping cart operations for individual customers.
 * Handles retrieving carts, adding and removing products,
 * and clearing cart contents.
 */
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    /**
     * Retrieves the shopping cart of the specified customer.
     * Creates an empty cart if the customer does not have one yet.
     *
     * @param customerId unique identifier of the customer
     * @return DTO representing the customer's shopping cart
     */
    @Override
    public CartDTO getCart(int customerId) {
        Cart cart = getOrCreateCart(customerId);
        synchronized (cart) {
            return CartMapper.toDTO(cart);
        }
    }

    /**
     * Adds a specified quantity of a product to the customer's cart.
     *
     * @param customerId unique identifier of the customer
     * @param productId unique identifier of the product
     * @param quantity quantity of the product to add
     * @return DTO representing the updated shopping cart
     * @throws java.util.NoSuchElementException if the product does not exist
     */
    @Override
    public CartDTO addProduct(int customerId, int productId, int quantity) {
        Product product = productRepository.findById(productId)
            .orElseThrow();

        Cart cart = getOrCreateCart(customerId);

        synchronized (cart) {
            cart.addProduct(product, quantity);
            cartRepository.save(customerId, cart);

            return CartMapper.toDTO(cart);
        }
    }

    /**
     * Removes a product completely from the customer's cart.
     *
     * @param customerId unique identifier of the customer
     * @param productId unique identifier of the product to remove
     * @return DTO representing the updated shopping cart
     */
    @Override
    public CartDTO removeProduct(int customerId, int productId) {
        Cart cart = getOrCreateCart(customerId);

        synchronized (cart) {
            cart.removeProduct(productId);
            cartRepository.save(customerId, cart);

            return CartMapper.toDTO(cart);
        }
    }

    /**
     * Removes all products from the customer's shopping cart.
     *
     * @param customerId unique identifier of the customer
     */
    @Override
    public void clearCart(int customerId) {
        Cart cart = getOrCreateCart(customerId);

        synchronized (cart) {
            cart.clearCart();
            cartRepository.save(customerId, cart);
        }
    }

    /**
     * Retrieves the customer's cart or creates and saves a new one
     * if no cart exists for the specified customer.
     *
     * @param customerId unique identifier of the customer
     * @return existing or newly created shopping cart
     */
    private Cart getOrCreateCart(int customerId) {
        return cartRepository.findCart(customerId)
            .orElseGet(() -> {
                Cart cart = Cart.create();
                cartRepository.save(customerId, cart);
                return cart;
            });
    }
}
