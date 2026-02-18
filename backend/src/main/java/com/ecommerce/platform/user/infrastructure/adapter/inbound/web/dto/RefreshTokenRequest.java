package com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank String refreshToken
) {
}
