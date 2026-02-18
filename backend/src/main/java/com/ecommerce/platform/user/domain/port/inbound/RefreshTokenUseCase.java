package com.ecommerce.platform.user.domain.port.inbound;

public interface RefreshTokenUseCase {

    AuthenticateUserUseCase.AuthResult refresh(String refreshTokenValue);

    void revokeRefreshToken(String refreshTokenValue);
}
