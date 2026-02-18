package com.ecommerce.platform.cart.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class CartItem {

    private UUID id;
    private UUID cartId;
    private UUID productId;
    private String productName;
    private String productImageUrl;
    private int quantity;
    private BigDecimal unitPrice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private CartItem() {
    }

    public static CartItem create(UUID cartId, UUID productId, String productName,
                                  String productImageUrl, int quantity, BigDecimal unitPrice) {
        CartItem item = new CartItem();
        item.cartId = cartId;
        item.productId = productId;
        item.productName = productName;
        item.productImageUrl = productImageUrl;
        item.quantity = quantity;
        item.unitPrice = unitPrice;
        return item;
    }

    public static CartItem reconstitute(UUID id, UUID cartId, UUID productId,
                                        String productName, String productImageUrl,
                                        int quantity, BigDecimal unitPrice,
                                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        CartItem item = new CartItem();
        item.id = id;
        item.cartId = cartId;
        item.productId = productId;
        item.productName = productName;
        item.productImageUrl = productImageUrl;
        item.quantity = quantity;
        item.unitPrice = unitPrice;
        item.createdAt = createdAt;
        item.updatedAt = updatedAt;
        return item;
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public void updateQuantity(int newQuantity) {
        this.quantity = newQuantity;
    }

    public UUID getId() { return id; }
    public UUID getCartId() { return cartId; }
    public UUID getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getProductImageUrl() { return productImageUrl; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
