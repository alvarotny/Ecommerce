package com.ecommerce.platform.user.application;

import com.ecommerce.platform.shared.infrastructure.security.JwtTokenProvider;
import com.ecommerce.platform.user.domain.exception.InvalidCredentialsException;
import com.ecommerce.platform.user.domain.model.RefreshToken;
import com.ecommerce.platform.user.domain.model.User;
import com.ecommerce.platform.user.domain.port.inbound.AuthenticateUserUseCase;
import com.ecommerce.platform.user.domain.port.outbound.PasswordEncoder;
import com.ecommerce.platform.user.domain.port.outbound.RefreshTokenRepository;
import com.ecommerce.platform.user.domain.port.outbound.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuthenticateUserService implements AuthenticateUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenRepository refreshTokenRepository;
    private final long accessTokenExpirationMs;

    public AuthenticateUserService(UserRepository userRepository,
                                    PasswordEncoder passwordEncoder,
                                    JwtTokenProvider jwtTokenProvider,
                                    RefreshTokenRepository refreshTokenRepository,
                                    @Value("${app.jwt.access-token-expiration-ms}") long accessTokenExpirationMs) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenRepository = refreshTokenRepository;
        this.accessTokenExpirationMs = accessTokenExpirationMs;
    }

    @Override
    public AuthResult authenticate(String email, String password) {
        User user = findUserByEmail(email);
        validatePassword(password, user.getPasswordHash());
        return generateTokens(user);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .filter(User::isActive)
                .orElseThrow(InvalidCredentialsException::new);
    }

    private void validatePassword(String rawPassword, String encodedPassword) {
        if (!passwordEncoder.matches(rawPassword, encodedPassword)) {
            throw new InvalidCredentialsException();
        }
    }

    private AuthResult generateTokens(User user) {
        String userId = user.getId().toString();
        String accessToken = jwtTokenProvider.generateAccessToken(userId, user.getEmail(), user.getRole().name());
        String refreshToken = createAndSaveRefreshToken(user);
        return new AuthResult(accessToken, refreshToken, accessTokenExpirationMs / 1000);
    }

    private String createAndSaveRefreshToken(User user) {
        String tokenValue = jwtTokenProvider.generateRefreshToken(user.getId().toString());
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(7);
        RefreshToken refreshToken = RefreshToken.create(user.getId(), tokenValue, expiresAt);
        refreshTokenRepository.save(refreshToken);
        return tokenValue;
    }
}
