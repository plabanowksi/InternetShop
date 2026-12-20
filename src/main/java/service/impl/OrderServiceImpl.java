package service.impl;

import dto.CartItemDTO;
import dto.OrderDTO;
import exception.*;
import lombok.RequiredArgsConstructor;
import model.Cart;
import model.CartItem;
import model.Customer;
import model.Order;
import model.Product;
import repository.CartRepository;
import repository.CustomerRepository;
import repository.OrderRepository;
import repository.ProductRepository;
import service.OrderService;
import util.IdGenerator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    @Override
    public OrderDTO createOrder(int customerId) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(CustomerNotFoundException::new);

        Cart cart = cartRepository.findCart()
            .orElseThrow(EmptyCartException::new);

        validateOrder(cart);

        List<CartItem> cartItems = new ArrayList<>(cart.getItems());

        Map<Integer, Product> productsToUpdate = new LinkedHashMap<>();
        Map<Integer, Integer> oldQuantities = new LinkedHashMap<>();

        validateStock(cartItems, productsToUpdate, oldQuantities);

        Order order = new Order(IdGenerator.nextOrderId(), customer, cart);

        boolean orderSaved = false;

        try {
            updateStock(cartItems, productsToUpdate);

            orderRepository.save(order);
            orderSaved = true;

            cart.clearCart();
            cartRepository.save(cart);

            return mapToDTO(order);

        } catch (RuntimeException e) {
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
                        cart.addProduct(item.getProduct(), item.getQuantity());
                    }
                    cartRepository.save(cart);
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

    private void validateOrder(Cart cart) {
        if (cart.isEmpty()) {
            throw new EmptyCartException();
        }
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

    private OrderDTO mapToDTO(Order order) {
        List<CartItemDTO> items = order.getItems()
            .stream()
            .map(item -> CartItemDTO.builder()
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .unitPrice(item.getProduct().getPrice())
                .totalPrice(item.getTotalPrice())
                .build())
            .toList();

        Customer customer = order.getCustomer();

        return OrderDTO.builder()
            .id(order.getId())
            .customerId(customer.getId())
            .customerName(customer.getFirstName() + " " + customer.getLastName())
            .items(items)
            .totalPrice(order.getTotalPrice())
            .orderDate(order.getOrderDate())
            .build();
    }
}
