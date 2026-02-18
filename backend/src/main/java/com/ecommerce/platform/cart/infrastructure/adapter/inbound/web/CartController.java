package com.ecommerce.platform.cart.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.cart.application.CartService;
import com.ecommerce.platform.cart.domain.model.Cart;
import com.ecommerce.platform.cart.infrastructure.adapter.inbound.web.dto.AddToCartRequest;
import com.ecommerce.platform.cart.infrastructure.adapter.inbound.web.dto.CartResponse;
import com.ecommerce.platform.cart.infrastructure.adapter.inbound.web.dto.UpdateCartItemRequest;
import com.ecommerce.platform.shared.infrastructure.security.UserPrincipal;
import com.ecommerce.platform.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @AuthenticationPrincipal UserPrincipal principal) {
        Cart cart = cartService.getCart(UUID.fromString(principal.getId()));
        return ResponseEntity.ok(ApiResponse.success(CartResponse.from(cart)));
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddToCartRequest request) {
        Cart cart = cartService.addItem(
                UUID.fromString(principal.getId()),
                request.productId(),
                request.quantity()
        );
        return ResponseEntity.ok(ApiResponse.success(CartResponse.from(cart)));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateItemQuantity(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        Cart cart = cartService.updateItemQuantity(
                UUID.fromString(principal.getId()),
                itemId,
                request.quantity()
        );
        return ResponseEntity.ok(ApiResponse.success(CartResponse.from(cart)));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID itemId) {
        Cart cart = cartService.removeItem(UUID.fromString(principal.getId()), itemId);
        return ResponseEntity.ok(ApiResponse.success(CartResponse.from(cart)));
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(
            @AuthenticationPrincipal UserPrincipal principal) {
        cartService.clearCart(UUID.fromString(principal.getId()));
        return ResponseEntity.noContent().build();
    }
}
