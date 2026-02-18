package com.ecommerce.platform.user.domain.exception;

import com.ecommerce.platform.shared.domain.exception.DomainException;

public class InvalidRefreshTokenException extends DomainException {

    public InvalidRefreshTokenException() {
        super("Refresh token is invalid, expired, or has been revoked");
    }
}
