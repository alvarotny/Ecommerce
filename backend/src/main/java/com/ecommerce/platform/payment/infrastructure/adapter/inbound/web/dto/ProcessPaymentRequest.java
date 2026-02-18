package com.ecommerce.platform.payment.infrastructure.adapter.inbound.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ProcessPaymentRequest(
        @NotNull UUID orderId,
        @NotBlank String method
) {
}
