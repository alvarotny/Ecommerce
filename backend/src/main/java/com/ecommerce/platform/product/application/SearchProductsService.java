package com.ecommerce.platform.product.application;

import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.inbound.SearchProductsUseCase;
import com.ecommerce.platform.product.domain.port.outbound.ProductRepository;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SearchProductsService implements SearchProductsUseCase {

    private final ProductRepository productRepository;

    public SearchProductsService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public PageResult<Product> search(SearchCriteria criteria) {
        return productRepository.search(criteria);
    }
}
