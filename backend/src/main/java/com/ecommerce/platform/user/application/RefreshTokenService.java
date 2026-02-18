package com.ecommerce.platform.user.application;

import com.ecommerce.platform.shared.infrastructure.security.JwtTokenProvider;
import com.ecommerce.platform.user.domain.exception.InvalidRefreshTokenException;
import com.ecommerce.platform.user.domain.model.RefreshToken;
import com.ecommerce.platform.user.domain.model.User;
import com.ecommerce.platform.user.domain.port.inbound.AuthenticateUserUseCase.AuthResult;
import com.ecommerce.platform.user.domain.port.inbound.RefreshTokenUseCase;
import com.ecommerce.platform.user.domain.port.outbound.RefreshTokenRepository;
import com.ecommerce.platform.user.domain.port.outbound.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class RefreshTokenService implements RefreshTokenUseCase {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final long accessTokenExpirationMs;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                                UserRepository userRepository,
                                JwtTokenProvider jwtTokenProvider,
                                @Value("${app.jwt.access-token-expiration-ms}") long accessTokenExpirationMs) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.accessTokenExpirationMs = accessTokenExpirationMs;
    }

    @Override
    public AuthResult refresh(String refreshTokenValue) {
        RefreshToken existingToken = findValidToken(refreshTokenValue);
        existingToken.revoke();
        refreshTokenRepository.save(existingToken);

        User user = findUserById(existingToken.getUserId());
        return rotateTokens(user);
    }

    @Override
    public void revokeRefreshToken(String refreshTokenValue) {
        RefreshToken token = findTokenByValue(refreshTokenValue);
        token.revoke();
        refreshTokenRepository.save(token);
    }

    private RefreshToken findValidToken(String tokenValue) {
        RefreshToken token = findTokenByValue(tokenValue);
        if (!token.isUsable()) {
            throw new InvalidRefreshTokenException();
        }
        return token;
    }

    private RefreshToken findTokenByValue(String tokenValue) {
        return refreshTokenRepository.findByToken(tokenValue)
                .orElseThrow(InvalidRefreshTokenException::new);
    }

    private User findUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(InvalidRefreshTokenException::new);
    }

    private AuthResult rotateTokens(User user) {
        String userId = user.getId().toString();
        String newAccessToken = jwtTokenProvider.generateAccessToken(userId, user.getEmail(), user.getRole().name());
        String newRefreshValue = jwtTokenProvider.generateRefreshToken(userId);

        LocalDateTime expiresAt = LocalDateTime.now().plusDays(7);
        RefreshToken newRefreshToken = RefreshToken.create(user.getId(), newRefreshValue, expiresAt);
        refreshTokenRepository.save(newRefreshToken);

        return new AuthResult(newAccessToken, newRefreshValue, accessTokenExpirationMs / 1000);
    }
}
