package com.ecommerce.platform.category.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.category.domain.model.Category;
import com.ecommerce.platform.category.domain.port.outbound.CategoryRepository;
import com.ecommerce.platform.category.infrastructure.adapter.outbound.persistence.entity.CategoryJpaEntity;
import com.ecommerce.platform.category.infrastructure.adapter.outbound.persistence.mapper.CategoryPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaCategoryRepository implements CategoryRepository {

    private final SpringDataCategoryRepository springDataRepository;

    public JpaCategoryRepository(SpringDataCategoryRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public List<Category> findAllActive() {
        return springDataRepository.findByActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(CategoryPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Category> findBySlug(String slug) {
        return springDataRepository.findBySlugAndActiveTrue(slug)
                .map(CategoryPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return springDataRepository.findById(id)
                .map(CategoryPersistenceMapper::toDomain);
    }

    @Override
    public Category save(Category category) {
        CategoryJpaEntity entity = CategoryPersistenceMapper.toJpaEntity(category);
        CategoryJpaEntity saved = springDataRepository.save(entity);
        return CategoryPersistenceMapper.toDomain(saved);
    }

    @Override
    public void deleteById(UUID id) {
        springDataRepository.deleteById(id);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return springDataRepository.existsBySlug(slug);
    }
}
