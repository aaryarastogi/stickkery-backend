package com.stickers.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stickers.entity.CartItem;
import com.stickers.repository.CartItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {
    @Autowired
    private CartItemRepository cartItemRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public List<CartItem> getCartItems(Integer userId) {
        return cartItemRepository.findByUserId(userId);
    }
    
    @Transactional
    public CartItem addToCart(Integer userId, CartItem cartItem) {
        // Check if item already exists in cart
        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndStickerId(
            userId, 
            cartItem.getStickerId()
        );
        
        if (existingItem.isPresent()) {
            // Update quantity
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + cartItem.getQuantity());
            return cartItemRepository.save(item);
        } else {
            // Add new item
            cartItem.setUserId(userId);
            return cartItemRepository.save(cartItem);
        }
    }
    
    @Transactional
    public CartItem updateQuantity(Integer userId, Integer cartItemId, Integer quantity) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        
        if (!cartItem.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized: Cart item does not belong to user");
        }
        
        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
            return null;
        }
        
        cartItem.setQuantity(quantity);
        return cartItemRepository.save(cartItem);
    }
    
    @Transactional
    public void removeFromCart(Integer userId, Integer cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        
        if (!cartItem.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized: Cart item does not belong to user");
        }
        
        cartItemRepository.delete(cartItem);
    }
    
    @Transactional
    public void clearCart(Integer userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}

