package com.ecommerce.platform.user.domain.port.outbound;

import com.ecommerce.platform.user.domain.model.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByToken(String token);

    void revokeAllByUserId(java.util.UUID userId);
}
