package com.ecommerce.platform.product.domain.port.outbound;

import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.inbound.SearchProductsUseCase.SearchCriteria;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

    Optional<Product> findById(UUID id);

    Optional<Product> findBySlug(String slug);

    PageResult<Product> search(SearchCriteria criteria);

    PageResult<Product> findByCategoryId(UUID categoryId, int page, int size);

    Product save(Product product);

    void deleteById(UUID id);

    boolean existsBySlug(String slug);
}
