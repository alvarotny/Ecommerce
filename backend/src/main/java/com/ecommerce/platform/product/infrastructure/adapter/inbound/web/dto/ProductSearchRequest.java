package com.ecommerce.platform.product.infrastructure.adapter.inbound.web.dto;

import com.ecommerce.platform.product.domain.port.inbound.SearchProductsUseCase.SearchCriteria;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductSearchRequest(
        String query,
        UUID categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Integer page,
        Integer size,
        String sortBy,
        String sortDirection
) {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final String DEFAULT_SORT_DIRECTION = "desc";

    public SearchCriteria toSearchCriteria() {
        return new SearchCriteria(
                query,
                categoryId,
                minPrice,
                maxPrice,
                page != null ? page : DEFAULT_PAGE,
                size != null ? size : DEFAULT_SIZE,
                sortBy != null ? sortBy : DEFAULT_SORT_BY,
                sortDirection != null ? sortDirection : DEFAULT_SORT_DIRECTION
        );
    }
}
