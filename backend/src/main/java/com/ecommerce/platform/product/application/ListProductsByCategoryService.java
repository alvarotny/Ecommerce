package com.ecommerce.platform.product.application;

import com.ecommerce.platform.category.domain.exception.CategoryNotFoundException;
import com.ecommerce.platform.category.domain.model.Category;
import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.port.inbound.ListProductsByCategoryUseCase;
import com.ecommerce.platform.product.domain.port.outbound.ProductRepository;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ListProductsByCategoryService implements ListProductsByCategoryUseCase {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ListProductsByCategoryService(ProductRepository productRepository,
                                         CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public PageResult<Product> listByCategory(String categorySlug, int page, int size) {
        Category category = findCategoryBySlug(categorySlug);
        return productRepository.findByCategoryId(category.getId(), page, size);
    }

    private Category findCategoryBySlug(String slug) {
        return categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new CategoryNotFoundException(slug));
    }
}
