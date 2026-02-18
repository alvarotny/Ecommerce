package com.ecommerce.platform.cart.domain.exception;

import com.ecommerce.platform.shared.domain.exception.ResourceNotFoundException;

public class CartNotFoundException extends ResourceNotFoundException {

    public CartNotFoundException(String identifier) {
        super("Cart", identifier);
    }
}
