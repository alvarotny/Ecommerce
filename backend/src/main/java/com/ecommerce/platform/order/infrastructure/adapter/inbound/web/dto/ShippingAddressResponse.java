package com.ecommerce.platform.order.infrastructure.adapter.inbound.web.dto;

import com.ecommerce.platform.order.domain.model.ShippingAddress;

public record ShippingAddressResponse(
        String street,
        String city,
        String state,
        String zipCode,
        String country
) {

    public static ShippingAddressResponse from(ShippingAddress address) {
        return new ShippingAddressResponse(
                address.street(),
                address.city(),
                address.state(),
                address.zipCode(),
                address.country()
        );
    }
}
