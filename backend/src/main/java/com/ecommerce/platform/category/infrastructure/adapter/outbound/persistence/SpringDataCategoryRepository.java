package com.ecommerce.platform.category.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.category.infrastructure.adapter.outbound.persistence.entity.CategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataCategoryRepository extends JpaRepository<CategoryJpaEntity, UUID> {

    List<CategoryJpaEntity> findByActiveTrueOrderByDisplayOrderAsc();

    Optional<CategoryJpaEntity> findBySlugAndActiveTrue(String slug);

    boolean existsBySlug(String slug);
}
