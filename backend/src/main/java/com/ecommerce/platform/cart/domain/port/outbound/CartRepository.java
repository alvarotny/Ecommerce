package com.ecommerce.platform.cart.domain.port.outbound;

import com.ecommerce.platform.cart.domain.model.Cart;

import java.util.Optional;
import java.util.UUID;

public interface CartRepository {

    Optional<Cart> findByUserId(UUID userId);

    Cart save(Cart cart);

    void addItem(UUID cartId, UUID productId, String productName,
                 String productImageUrl, int quantity, java.math.BigDecimal unitPrice);

    void updateItemQuantity(UUID itemId, int quantity);

    void removeItem(UUID itemId);

    void clearItems(UUID cartId);
}
