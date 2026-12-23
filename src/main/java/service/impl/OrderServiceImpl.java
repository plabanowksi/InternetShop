package service.impl;

import dto.OrderDTO;
import enums.DiscountCode;
import exception.CustomerNotFoundException;
import exception.EmptyCartException;
import exception.InsufficientStockException;
import exception.OrderProcessingException;
import exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import mapper.OrderMapper;
import model.Cart;
import model.CartItem;
import model.Customer;
import model.Order;
import model.Product;
import repository.CartRepository;
import repository.CustomerRepository;
import repository.OrderRepository;
import repository.ProductRepository;
import service.InvoiceService;
import service.OrderService;
import util.IdGenerator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * Implements order processing operations.
 * Handles customer and cart validation, stock verification,
 * discount code resolution, order creation, invoice generation
 * and rollback in case of processing failure.
 */
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final InvoiceService invoiceService;
    private final ExecutorService orderExecutor;
    private final Object stockLock = new Object();

    /**
     * Creates an order for the specified customer based on their cart.
     * Locks the cart for the duration of the entire operation to prevent
     * concurrent modifications. Validates available stock, applies a
     * discount, updates product quantities and generates an invoice.
     * If processing fails, attempts to restore the previous state.
     *
     * @param customerId   unique identifier of the customer
     * @param discountCode discount code entered by the customer;
     *                     may be null or blank
     * @return DTO representing the created order
     * @throws CustomerNotFoundException  if the customer does not exist
     * @throws EmptyCartException         if the customer has no cart
     *                                    or the cart is empty
     * @throws ProductNotFoundException   if a product from the cart
     *                                    no longer exists
     * @throws InsufficientStockException if there is not enough stock
     *                                    to fulfill the order
     * @throws OrderProcessingException   if an error occurs during
     *                                    order processing
     */
    @Override
    public OrderDTO createOrder(int customerId, String discountCode) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(CustomerNotFoundException::new);

        Cart cart = cartRepository.findCart(customerId)
            .orElseThrow(EmptyCartException::new);

        synchronized (cart) {
            if (cart.isEmpty()) {
                throw new EmptyCartException();
            }

            DiscountCode discount = resolveDiscountCode(discountCode);
            List<CartItem> cartItems = new ArrayList<>(cart.getItems());

            Map<Integer, Product> productsToUpdate = new LinkedHashMap<>();
            Map<Integer, Integer> oldQuantities = new LinkedHashMap<>();

            synchronized (stockLock) {
                validateStock(cartItems, productsToUpdate, oldQuantities);

                Order order = new Order(
                    IdGenerator.nextOrderId(),
                    customer,
                    cart,
                    discount
                );

                boolean orderSaved = false;
                boolean invoiceCreated = false;

                try {
                    updateStock(cartItems, productsToUpdate);

                    orderRepository.save(order);
                    orderSaved = true;

                    invoiceService.createInvoice(order.getId());
                    invoiceCreated = true;

                    cart.clearCart();
                    cartRepository.save(customerId, cart);

                    return OrderMapper.toDTO(order);

                } catch (RuntimeException e) {
                    if (invoiceCreated) {
                        try {
                            invoiceService.deleteInvoiceByOrderId(order.getId());
                        } catch (RuntimeException rollbackException) {
                            e.addSuppressed(rollbackException);
                        }
                    }

                    rollbackStock(productsToUpdate, oldQuantities, e);

                    if (orderSaved) {
                        try {
                            orderRepository.delete(order);
                        } catch (RuntimeException rollbackException) {
                            e.addSuppressed(rollbackException);
                        }
                    }

                    if (cart.isEmpty()) {
                        try {
                            for (CartItem item : cartItems) {
                                cart.addProduct(
                                    item.getProduct(),
                                    item.getQuantity()
                                );
                            }

                            cartRepository.save(customerId, cart);
                        } catch (RuntimeException rollbackException) {
                            e.addSuppressed(rollbackException);
                        }
                    }

                    if (e instanceof OrderProcessingException exception) {
                        throw exception;
                    }

                    throw new OrderProcessingException(e);
                }
            }
        }
    }

    /**
     * Submits order processing to the configured executor
     * and returns immediately without waiting for completion.
     *
     * @param customerId   unique identifier of the customer
     * @param discountCode discount code entered by the customer;
     *                     may be null or blank
     * @return future containing the created order DTO or an exception
     */
    @Override
    public CompletableFuture<OrderDTO> createOrderAsync(
        int customerId,
        String discountCode
    ) {
        return CompletableFuture.supplyAsync(
            () -> createOrder(customerId, discountCode),
            orderExecutor
        );
    }

    /**
     * Resolves a discount code by comparing the provided value
     * with the available discount codes.
     *
     * @param code discount code entered by the customer
     * @return matching discount code, or null if the code is
     * null, blank or invalid
     */
    private DiscountCode resolveDiscountCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }

        String normalizedCode = code.trim().toLowerCase(Locale.ROOT);

        return Arrays.stream(DiscountCode.values())
            .filter(discount -> discount.getCode()
                .toLowerCase(Locale.ROOT)
                .equals(normalizedCode))
            .findFirst()
            .orElse(null);
    }

    /**
     * Checks whether sufficient stock is available for every product
     * in the cart and stores the current product quantities for
     * potential rollback.
     *
     * @param cartItems        items included in the order
     * @param productsToUpdate map used to store products that
     *                         will have their stock updated
     * @param oldQuantities    map used to store original product quantities
     * @throws ProductNotFoundException   if a product cannot be found
     * @throws InsufficientStockException if available stock is insufficient
     */
    private void validateStock(
        List<CartItem> cartItems,
        Map<Integer, Product> productsToUpdate,
        Map<Integer, Integer> oldQuantities
    ) {
        for (CartItem item : cartItems) {
            int productId = item.getProduct().getId();

            Product product = productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);

            if (product.getQuantity() < item.getQuantity()) {
                throw new InsufficientStockException();
            }

            productsToUpdate.put(productId, product);
            oldQuantities.put(productId, product.getQuantity());
        }
    }

    /**
     * Decreases the stock quantity of products included in the order.
     *
     * @param cartItems        items included in the order
     * @param productsToUpdate map containing products whose stock
     *                         quantities must be updated
     */
    private void updateStock(
        List<CartItem> cartItems,
        Map<Integer, Product> productsToUpdate
    ) {
        for (CartItem item : cartItems) {
            Product product = productsToUpdate.get(item.getProduct().getId());

            product.setQuantity(product.getQuantity() - item.getQuantity());

            productRepository.update(product.getId(), product);
        }
    }

    /**
     * Attempts to restore the original stock quantities after
     * an order processing failure.
     *
     * @param productsToUpdate  map containing products whose stock
     *                          quantities were modified
     * @param oldQuantities     map containing original stock quantities
     * @param originalException exception that caused the rollback
     */
    private void rollbackStock(
        Map<Integer, Product> productsToUpdate,
        Map<Integer, Integer> oldQuantities,
        RuntimeException originalException
    ) {
        for (Map.Entry<Integer, Integer> entry : oldQuantities.entrySet()) {
            Product product = productsToUpdate.get(entry.getKey());

            try {
                product.setQuantity(entry.getValue());
                productRepository.update(product.getId(), product);
            } catch (RuntimeException rollbackException) {
                originalException.addSuppressed(rollbackException);
            }
        }
    }
}