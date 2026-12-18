package com.medicare.store.service;

import com.medicare.store.model.Cart;
import com.medicare.store.model.CartItem;
import com.medicare.store.model.Medicine;
import com.medicare.store.model.User;
import com.medicare.store.repository.CartItemRepository;
import com.medicare.store.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private MedicineService medicineService;

    public Cart getCartForUser(User user) {
        Optional<Cart> cartOpt = cartRepository.findByUserId(user.getId());
        if (cartOpt.isPresent()) {
            return cartOpt.get();
        }
        Cart newCart = new Cart();
        newCart.setUser(user);
        return cartRepository.save(newCart);
    }

    public void addToCart(User user, Long medicineId, int quantity) {
        Cart cart = getCartForUser(user);
        Medicine medicine = medicineService.getMedicineById(medicineId);
        
        if (medicine == null || medicine.getStockQuantity() < quantity) {
            throw new RuntimeException("Medicine not available in requested quantity.");
        }

        // Check if item already exists in cart
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getMedicine().getId().equals(medicineId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setMedicine(medicine);
            newItem.setQuantity(quantity);
            cartItemRepository.save(newItem);
        }
    }

    public void updateCartItemQuantity(Long cartItemId, int quantity) {
        Optional<CartItem> itemOpt = cartItemRepository.findById(cartItemId);
        if (itemOpt.isPresent()) {
            CartItem item = itemOpt.get();
            if (quantity <= 0) {
                cartItemRepository.delete(item);
            } else {
                item.setQuantity(quantity);
                cartItemRepository.save(item);
            }
        }
    }

    public void removeCartItem(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }
    
    public void clearCart(Cart cart) {
        cartItemRepository.deleteAll(cart.getItems());
    }
}
