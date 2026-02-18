package com.ecommerce.platform.product.domain.exception;

import com.ecommerce.platform.shared.domain.exception.ResourceNotFoundException;

public class ProductNotFoundException extends ResourceNotFoundException {

    public ProductNotFoundException(String identifier) {
        super("Product", identifier);
    }
}
