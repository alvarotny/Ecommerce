package com.ecommerce.platform.product.application;

import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import com.ecommerce.platform.product.domain.exception.ProductNotFoundException;
import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.inbound.UpdateProductUseCase;
import com.ecommerce.platform.product.domain.port.outbound.ProductRepository;
import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class UpdateProductService implements UpdateProductUseCase {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public UpdateProductService(ProductRepository productRepository,
                                CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Product update(UUID id, UUID categoryId, String name, String description,
                          BigDecimal price, int stockQuantity, String imageUrl) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id.toString()));

        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessRuleViolationException("Category not found"));

        String slug = generateSlug(name);
        if (!slug.equals(existing.getSlug()) && productRepository.existsBySlug(slug)) {
            slug = slug + "-" + UUID.randomUUID().toString().substring(0, 6);
        }

        Product updated = Product.reconstitute(
                existing.getId(), categoryId, name, slug, description,
                price, stockQuantity, imageUrl, existing.getStatus(),
                existing.getCreatedAt(), existing.getUpdatedAt(),
                existing.getBrand(), existing.getSku(), existing.getWeight(),
                existing.getDimensions(), existing.getWarrantyInformation(),
                existing.getShippingInformation(), existing.getReturnPolicy(),
                existing.getRating(), existing.getReviews(), existing.getBarcode(),
                existing.getImages()
        );

        return productRepository.save(updated);
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
