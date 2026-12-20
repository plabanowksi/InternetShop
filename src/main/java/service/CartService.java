package service;

import dto.CartDTO;

public interface CartService {
    CartDTO getCart();
    CartDTO addProduct(int productId, int quantity);
    CartDTO removeProduct(int productId);
    void clearCart();
}