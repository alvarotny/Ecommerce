package com.ecommerce.platform.order.domain.exception;

import com.ecommerce.platform.shared.domain.exception.ResourceNotFoundException;

public class OrderNotFoundException extends ResourceNotFoundException {

    public OrderNotFoundException(String identifier) {
        super("Order", identifier);
    }
}
