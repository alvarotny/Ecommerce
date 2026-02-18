package com.ecommerce.platform.order.domain.model;

public record ShippingAddress(
        String street,
        String city,
        String state,
        String zipCode,
        String country
) {

    public ShippingAddress {
        if (street == null || street.isBlank()) throw new IllegalArgumentException("Street is required");
        if (city == null || city.isBlank()) throw new IllegalArgumentException("City is required");
        if (state == null || state.isBlank()) throw new IllegalArgumentException("State is required");
        if (zipCode == null || zipCode.isBlank()) throw new IllegalArgumentException("Zip code is required");
        if (country == null || country.isBlank()) throw new IllegalArgumentException("Country is required");
    }
}
