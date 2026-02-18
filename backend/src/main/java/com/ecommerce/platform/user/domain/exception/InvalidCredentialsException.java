package com.ecommerce.platform.user.domain.exception;

import com.ecommerce.platform.shared.domain.exception.DomainException;

public class InvalidCredentialsException extends DomainException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
