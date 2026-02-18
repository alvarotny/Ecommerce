package com.ecommerce.platform.cart.infrastructure.adapter.inbound.web.dto;

import com.ecommerce.platform.cart.domain.model.Cart;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CartResponse(
        UUID cartId,
        List<CartItemResponse> items,
        BigDecimal totalAmount,
        int totalItems
) {

    public static CartResponse from(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(CartItemResponse::from)
                .toList();

        return new CartResponse(
                cart.getId(),
                items,
                cart.getTotalAmount(),
                cart.getTotalItems()
        );
    }
}
