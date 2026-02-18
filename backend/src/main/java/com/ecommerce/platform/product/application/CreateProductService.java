package com.ecommerce.platform.product.application;

import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.inbound.CreateProductUseCase;
import com.ecommerce.platform.product.domain.port.outbound.ProductRepository;
import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class CreateProductService implements CreateProductUseCase {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public CreateProductService(ProductRepository productRepository,
                                CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Product create(UUID categoryId, String name, String description,
                          BigDecimal price, int stockQuantity, String imageUrl) {
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessRuleViolationException("Category not found"));

        String slug = generateSlug(name);

        if (productRepository.existsBySlug(slug)) {
            slug = slug + "-" + UUID.randomUUID().toString().substring(0, 6);
        }

        Product product = Product.create(categoryId, name, slug, description,
                price, stockQuantity, imageUrl);

        return productRepository.save(product);
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
