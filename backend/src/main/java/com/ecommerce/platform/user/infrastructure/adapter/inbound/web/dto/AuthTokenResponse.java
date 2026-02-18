package com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto;

import com.ecommerce.platform.user.domain.port.inbound.AuthenticateUserUseCase;

public record AuthTokenResponse(
        String accessToken,
        String refreshToken,
        long expiresIn,
        String tokenType
) {

    public static AuthTokenResponse from(AuthenticateUserUseCase.AuthResult result) {
        return new AuthTokenResponse(
                result.accessToken(),
                result.refreshToken(),
                result.expiresIn(),
                "Bearer"
        );
    }
}
