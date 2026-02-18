package com.ecommerce.platform.cart.domain.exception;

import com.ecommerce.platform.shared.domain.exception.ResourceNotFoundException;

public class CartItemNotFoundException extends ResourceNotFoundException {

    public CartItemNotFoundException(String identifier) {
        super("CartItem", identifier);
    }
}
