package service.impl;

import dto.OrderDTO;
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
import enums.DiscountCode;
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

@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final InvoiceService invoiceService;

    @Override
    public synchronized OrderDTO createOrder(
        int customerId,
        String discountCode
    ) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(CustomerNotFoundException::new);

        Cart cart = cartRepository.findCart(customerId)
            .orElseThrow(EmptyCartException::new);

        if (cart.isEmpty()) {
            throw new EmptyCartException();
        }

        DiscountCode discount = resolveDiscountCode(discountCode);

        List<CartItem> cartItems;

        synchronized (cart) {
            cartItems = new ArrayList<>(cart.getItems());
        }

        Map<Integer, Product> productsToUpdate = new LinkedHashMap<>();
        Map<Integer, Integer> oldQuantities = new LinkedHashMap<>();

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

            synchronized (cart) {
                cart.clearCart();
            }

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

            synchronized (cart) {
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
            }

            if (e instanceof OrderProcessingException exception) {
                throw exception;
            }

            throw new OrderProcessingException(e);
        }
    }

    private DiscountCode resolveDiscountCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }

        String normalizedCode = code.trim().toLowerCase(Locale.ROOT);

        return Arrays.stream(DiscountCode.values())
            .filter(discount -> discount.name()
                .toLowerCase(Locale.ROOT)
                .equals(normalizedCode))
            .findFirst()
            .orElse(null);
    }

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