package com.ecommerce.platform.product.application;

import com.ecommerce.platform.product.domain.exception.ProductNotFoundException;
import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.inbound.GetProductUseCase;
import com.ecommerce.platform.product.domain.port.outbound.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetProductService implements GetProductUseCase {

    private final ProductRepository productRepository;

    public GetProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product getBySlug(String slug) {
        return productRepository.findBySlug(slug)
                .orElseThrow(() -> new ProductNotFoundException(slug));
    }
}
