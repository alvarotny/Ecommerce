package com.ecommerce.platform.category.infrastructure.adapter.inbound.web.dto;

import com.ecommerce.platform.category.domain.port.inbound.GetCategoryTreeUseCase.CategoryTreeNode;

import java.util.List;
import java.util.UUID;

public record CategoryTreeResponse(
        UUID id,
        String name,
        String slug,
        String description,
        List<CategoryTreeResponse> children
) {

    public static CategoryTreeResponse from(CategoryTreeNode node) {
        List<CategoryTreeResponse> childResponses = node.children().stream()
                .map(CategoryTreeResponse::from)
                .toList();

        return new CategoryTreeResponse(
                node.category().getId(),
                node.category().getName(),
                node.category().getSlug(),
                node.category().getDescription(),
                childResponses
        );
    }
}
