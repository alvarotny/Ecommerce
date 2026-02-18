package com.ecommerce.platform.product.application;

import com.ecommerce.platform.product.domain.exception.ProductNotFoundException;
import com.ecommerce.platform.product.domain.port.inbound.DeleteProductUseCase;
import com.ecommerce.platform.product.domain.port.outbound.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class DeleteProductService implements DeleteProductUseCase {

    private final ProductRepository productRepository;

    public DeleteProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void delete(UUID id) {
        productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id.toString()));

        productRepository.deleteById(id);
    }
}
