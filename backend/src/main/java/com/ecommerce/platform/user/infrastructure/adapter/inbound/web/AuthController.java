package com.ecommerce.platform.user.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.shared.infrastructure.web.ApiResponse;
import com.ecommerce.platform.user.domain.model.User;
import com.ecommerce.platform.user.domain.port.inbound.AuthenticateUserUseCase;
import com.ecommerce.platform.user.domain.port.inbound.RefreshTokenUseCase;
import com.ecommerce.platform.user.domain.port.inbound.RegisterUserUseCase;
import com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto.AuthTokenResponse;
import com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto.LoginRequest;
import com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto.RefreshTokenRequest;
import com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto.RegisterRequest;
import com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto.UserProfileResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final AuthenticateUserUseCase authenticateUserUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;

    public AuthController(RegisterUserUseCase registerUserUseCase,
                          AuthenticateUserUseCase authenticateUserUseCase,
                          RefreshTokenUseCase refreshTokenUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.authenticateUserUseCase = authenticateUserUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserProfileResponse>> register(@Valid @RequestBody RegisterRequest request) {
        User user = registerUserUseCase.register(
                request.email(), request.password(), request.firstName(), request.lastName()
        );
        UserProfileResponse response = UserProfileResponse.from(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthenticateUserUseCase.AuthResult result = authenticateUserUseCase.authenticate(
                request.email(), request.password()
        );
        AuthTokenResponse response = AuthTokenResponse.from(result);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        AuthenticateUserUseCase.AuthResult result = refreshTokenUseCase.refresh(request.refreshToken());
        AuthTokenResponse response = AuthTokenResponse.from(result);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        refreshTokenUseCase.revokeRefreshToken(request.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
