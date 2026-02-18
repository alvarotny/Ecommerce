package com.ecommerce.platform.category.infrastructure.adapter.inbound.web.dto;

import com.ecommerce.platform.category.domain.model.Category;

import java.util.UUID;

public record CategoryResponse(
        UUID id,
        UUID parentId,
        String name,
        String slug,
        String description,
        int displayOrder
) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getParentId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getDisplayOrder()
        );
    }
}
