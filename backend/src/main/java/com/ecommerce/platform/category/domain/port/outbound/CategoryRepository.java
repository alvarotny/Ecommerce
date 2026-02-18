package com.ecommerce.platform.category.domain.port.outbound;

import com.ecommerce.platform.category.domain.model.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {

    List<Category> findAllActive();

    Optional<Category> findBySlug(String slug);

    Optional<Category> findById(UUID id);

    Category save(Category category);

    void deleteById(UUID id);

    boolean existsBySlug(String slug);
}
