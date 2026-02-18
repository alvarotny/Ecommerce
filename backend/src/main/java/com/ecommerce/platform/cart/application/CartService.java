package com.ecommerce.platform.cart.application;

import com.ecommerce.platform.cart.domain.exception.CartItemNotFoundException;
import com.ecommerce.platform.cart.domain.model.Cart;
import com.ecommerce.platform.cart.domain.model.CartItem;
import com.ecommerce.platform.cart.domain.port.outbound.CartRepository;
import com.ecommerce.platform.product.domain.exception.ProductNotFoundException;
import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.outbound.ProductRepository;
import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public Cart getCart(UUID userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(Cart.create(userId)));
    }

    public Cart addItem(UUID userId, UUID productId, int quantity) {
        if (quantity <= 0) {
            throw new BusinessRuleViolationException("Quantity must be greater than zero");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId.toString()));

        if (!product.isAvailable()) {
            throw new BusinessRuleViolationException("Product is not available");
        }

        if (product.getStockQuantity() < quantity) {
            throw new BusinessRuleViolationException("Insufficient stock. Available: " + product.getStockQuantity());
        }

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(Cart.create(userId)));

        Optional<CartItem> existingItem = cart.findItemByProductId(productId);
        if (existingItem.isPresent()) {
            int newQuantity = existingItem.get().getQuantity() + quantity;
            if (product.getStockQuantity() < newQuantity) {
                throw new BusinessRuleViolationException("Insufficient stock. Available: " + product.getStockQuantity());
            }
            cartRepository.updateItemQuantity(existingItem.get().getId(), newQuantity);
        } else {
            cartRepository.addItem(cart.getId(), productId, product.getName(),
                    product.getImageUrl(), quantity, product.getPrice());
        }

        return cartRepository.findByUserId(userId).orElseThrow();
    }

    public Cart updateItemQuantity(UUID userId, UUID itemId, int quantity) {
        if (quantity <= 0) {
            throw new BusinessRuleViolationException("Quantity must be greater than zero");
        }

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessRuleViolationException("Cart not found"));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(itemId.toString()));

        Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(item.getProductId().toString()));

        if (product.getStockQuantity() < quantity) {
            throw new BusinessRuleViolationException("Insufficient stock. Available: " + product.getStockQuantity());
        }

        cartRepository.updateItemQuantity(itemId, quantity);
        return cartRepository.findByUserId(userId).orElseThrow();
    }

    public Cart removeItem(UUID userId, UUID itemId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessRuleViolationException("Cart not found"));

        cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(itemId.toString()));

        cartRepository.removeItem(itemId);
        return cartRepository.findByUserId(userId).orElseThrow();
    }

    public void clearCart(UUID userId) {
        cartRepository.findByUserId(userId).ifPresent(cart ->
                cartRepository.clearItems(cart.getId()));
    }
}
