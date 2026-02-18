package com.ecommerce.platform.user.domain.exception;

import com.ecommerce.platform.shared.domain.exception.DomainException;

public class EmailAlreadyExistsException extends DomainException {

    public EmailAlreadyExistsException(String email) {
        super("An account with email '%s' already exists".formatted(email));
    }
}
