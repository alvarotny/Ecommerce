package com.ecommerce.platform.cart.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class Cart {

    private UUID id;
    private UUID userId;
    private List<CartItem> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Cart() {
        this.items = new ArrayList<>();
    }

    public static Cart create(UUID userId) {
        Cart cart = new Cart();
        cart.userId = userId;
        return cart;
    }

    public static Cart reconstitute(UUID id, UUID userId, List<CartItem> items,
                                    LocalDateTime createdAt, LocalDateTime updatedAt) {
        Cart cart = new Cart();
        cart.id = id;
        cart.userId = userId;
        cart.items = new ArrayList<>(items);
        cart.createdAt = createdAt;
        cart.updatedAt = updatedAt;
        return cart;
    }

    public Optional<CartItem> findItemByProductId(UUID productId) {
        return items.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst();
    }

    public BigDecimal getTotalAmount() {
        return items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getTotalItems() {
        return items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public List<CartItem> getItems() { return Collections.unmodifiableList(items); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
