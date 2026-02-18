package com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MercadoLibreImportRequest(
        @NotBlank(message = "mlId is required")
        String mlId,

        @NotNull(message = "categoryId is required")
        UUID categoryId
) {}
