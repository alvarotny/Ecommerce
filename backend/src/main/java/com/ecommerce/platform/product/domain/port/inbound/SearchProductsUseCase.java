package com.ecommerce.platform.product.domain.port.inbound;

import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;

import java.math.BigDecimal;
import java.util.UUID;

public interface SearchProductsUseCase {

    PageResult<Product> search(SearchCriteria criteria);

    record SearchCriteria(
            String query,
            UUID categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String sortDirection
    ) {
    }
}
