package com.ecommerce.platform.category.application;

import com.ecommerce.platform.category.domain.model.Category;
import com.ecommerce.platform.category.domain.port.inbound.CreateCategoryUseCase;
import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class CreateCategoryService implements CreateCategoryUseCase {

    private final CategoryRepository categoryRepository;

    public CreateCategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Category create(String name, String description, UUID parentId, int displayOrder) {
        String slug = generateSlug(name);

        if (categoryRepository.existsBySlug(slug)) {
            throw new BusinessRuleViolationException("A category with slug '%s' already exists".formatted(slug));
        }

        if (parentId != null) {
            categoryRepository.findById(parentId)
                    .orElseThrow(() -> new BusinessRuleViolationException("Parent category not found"));
        }

        Category category = Category.create(name, slug, description, parentId, displayOrder);
        return categoryRepository.save(category);
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
