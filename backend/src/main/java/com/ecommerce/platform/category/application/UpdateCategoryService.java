package com.ecommerce.platform.category.application;

import com.ecommerce.platform.category.domain.exception.CategoryNotFoundException;
import com.ecommerce.platform.category.domain.model.Category;
import com.ecommerce.platform.category.domain.port.inbound.UpdateCategoryUseCase;
import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UpdateCategoryService implements UpdateCategoryUseCase {

    private final CategoryRepository categoryRepository;

    public UpdateCategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Category update(UUID id, String name, String description, UUID parentId, int displayOrder) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id.toString()));

        String slug = generateSlug(name);

        if (!slug.equals(existing.getSlug()) && categoryRepository.existsBySlug(slug)) {
            throw new BusinessRuleViolationException("A category with slug '%s' already exists".formatted(slug));
        }

        if (parentId != null && parentId.equals(id)) {
            throw new BusinessRuleViolationException("A category cannot be its own parent");
        }

        Category updated = Category.reconstitute(
                existing.getId(), parentId, name, slug, description,
                displayOrder, existing.isActive(),
                existing.getCreatedAt(), existing.getUpdatedAt()
        );

        return categoryRepository.save(updated);
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
