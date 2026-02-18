package com.ecommerce.platform.category.domain.exception;

import com.ecommerce.platform.shared.domain.exception.ResourceNotFoundException;

public class CategoryNotFoundException extends ResourceNotFoundException {

    public CategoryNotFoundException(String identifier) {
        super("Category", identifier);
    }
}
