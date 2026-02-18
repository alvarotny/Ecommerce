package com.ecommerce.platform.order.infrastructure.adapter.inbound.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlaceOrderRequest(
        @NotBlank @Size(max = 255) String shippingStreet,
        @NotBlank @Size(max = 100) String shippingCity,
        @NotBlank @Size(max = 100) String shippingState,
        @NotBlank @Size(max = 20) String shippingZipCode,
        @NotBlank @Size(max = 100) String shippingCountry
) {
}
