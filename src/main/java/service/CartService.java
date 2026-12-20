package service;

import dto.CartDTO;

public interface CartService {
    CartDTO getCart(int customerId);
    CartDTO addProduct(int customerId, int productId, int quantity);
    CartDTO removeProduct(int customerId, int productId);
    void clearCart(int customerId);
}