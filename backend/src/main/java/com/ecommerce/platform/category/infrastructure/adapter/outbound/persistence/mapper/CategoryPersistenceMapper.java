package com.ecommerce.platform.category.infrastructure.adapter.outbound.persistence.mapper;

import com.ecommerce.platform.category.domain.model.Category;
import com.ecommerce.platform.category.infrastructure.adapter.outbound.persistence.entity.CategoryJpaEntity;

public final class CategoryPersistenceMapper {

    private CategoryPersistenceMapper() {
    }

    public static CategoryJpaEntity toJpaEntity(Category domain) {
        CategoryJpaEntity entity = new CategoryJpaEntity();
        entity.setId(domain.getId());
        entity.setParentId(domain.getParentId());
        entity.setName(domain.getName());
        entity.setSlug(domain.getSlug());
        entity.setDescription(domain.getDescription());
        entity.setDisplayOrder(domain.getDisplayOrder());
        entity.setActive(domain.isActive());
        return entity;
    }

    public static Category toDomain(CategoryJpaEntity entity) {
        return Category.reconstitute(
                entity.getId(),
                entity.getParentId(),
                entity.getName(),
                entity.getSlug(),
                entity.getDescription(),
                entity.getDisplayOrder(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
