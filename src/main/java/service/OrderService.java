package service;

import dto.OrderDTO;

public interface OrderService {
    OrderDTO createOrder(int customerId, String discountCode);
}