package service;

import dto.CartDTO;
import exception.InsufficientStockException;
import exception.ProductNotFoundInCartException;
import model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.inmemory.InMemoryCartRepository;
import repository.inmemory.InMemoryProductRepository;
import service.impl.CartServiceImpl;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class CartServiceImplTest {

    private final InMemoryCartRepository carts = new InMemoryCartRepository();
    private final InMemoryProductRepository products = new InMemoryProductRepository();
    private final CartService service = new CartServiceImpl(carts, products);

    @BeforeEach
    void setUp() {
        products.save(new Product(1, "Mouse", new BigDecimal("10.00"), 5));
        products.save(new Product(2, "Keyboard", new BigDecimal("20.00"), 5));
    }

    @Test
    void getCartCreatesAndSavesEmptyCart() {
        CartDTO cart = service.getCart(1);

        assertTrue(cart.isEmpty());
        assertTrue(carts.findCart(1).isPresent());
    }

    @Test
    void addProductReturnsUpdatedCart() {
        CartDTO cart = service.addProduct(1, 1, 3);

        assertEquals(1, cart.getItems().size());
        assertEquals(3, cart.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("30.00"), cart.getTotalPrice());
    }

    @Test
    void addingUnknownProductFailsWithoutCreatingCart() {
        assertThrows(NoSuchElementException.class, () -> service.addProduct(1, 99, 1));
        assertTrue(carts.findCart(1).isEmpty());
    }

    @Test
    void addingMoreThanStockFails() {
        assertThrows(InsufficientStockException.class, () -> service.addProduct(1, 1, 6));
        assertTrue(service.getCart(1).isEmpty());
    }

    @Test
    void removeProductKeepsOtherItems() {
        service.addProduct(1, 1, 1);
        service.addProduct(1, 2, 1);

        CartDTO cart = service.removeProduct(1, 1);

        assertEquals(1, cart.getItems().size());
        assertEquals(2, cart.getItems().get(0).getProductId());
    }

    @Test
    void removingProductNotInCartFails() {
        assertThrows(ProductNotFoundInCartException.class, () -> service.removeProduct(1, 1));
    }

    @Test
    void clearCartOnlyClearsThatCustomer() {
        service.addProduct(1, 1, 1);
        service.addProduct(2, 1, 1);

        service.clearCart(1);

        assertTrue(service.getCart(1).isEmpty());
        assertFalse(service.getCart(2).isEmpty());
    }
}
