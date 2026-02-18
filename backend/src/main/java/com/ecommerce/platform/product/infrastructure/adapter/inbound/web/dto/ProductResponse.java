package com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto;

import com.ecommerce.platform.product.domain.model.Product;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        UUID categoryId,
        String name,
        String slug,
        String description,
        BigDecimal price,
        int stockQuantity,
        String imageUrl,
        String status,
        boolean available,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        // Enrichment fields
        String brand,
        String sku,
        BigDecimal weight,
        Object dimensions,
        String warrantyInformation,
        String shippingInformation,
        String returnPolicy,
        BigDecimal rating,
        Object reviews,
        String barcode,
        Object images
) {

    private static final ObjectMapper JSON = new ObjectMapper();

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getCategoryId(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getImageUrl(),
                product.getStatus().name(),
                product.isAvailable(),
                product.getCreatedAt(),
                product.getUpdatedAt(),
                product.getBrand(),
                product.getSku(),
                product.getWeight(),
                parseJson(product.getDimensions()),
                product.getWarrantyInformation(),
                product.getShippingInformation(),
                product.getReturnPolicy(),
                product.getRating(),
                parseJson(product.getReviews()),
                product.getBarcode(),
                parseJson(product.getImages())
        );
    }

    /** Parse a JSON string into a generic Java object (Map or List) for proper
     *  JSON serialization in the API response.  Returns null on blank/invalid input. */
    private static Object parseJson(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            return JSON.readValue(json, new TypeReference<Object>() {});
        } catch (Exception e) {
            return null;
        }
    }
}
