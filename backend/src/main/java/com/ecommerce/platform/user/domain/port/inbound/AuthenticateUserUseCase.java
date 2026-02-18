package com.ecommerce.platform.user.domain.port.inbound;

public interface AuthenticateUserUseCase {

    AuthResult authenticate(String email, String password);

    record AuthResult(String accessToken, String refreshToken, long expiresIn) {
    }
}
