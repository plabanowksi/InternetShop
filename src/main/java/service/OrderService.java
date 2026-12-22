package service;

import dto.OrderDTO;
import java.util.concurrent.CompletableFuture;

public interface OrderService {
    OrderDTO createOrder(int customerId, String discountCode);
    CompletableFuture<OrderDTO> createOrderAsync(int customerId, String discountCode);
}