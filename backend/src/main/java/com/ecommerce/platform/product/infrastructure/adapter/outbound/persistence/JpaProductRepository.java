package com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.product.domain.model.Product;
import com.ecommerce.platform.product.domain.model.ProductStatus;
import com.ecommerce.platform.product.domain.port.inbound.SearchProductsUseCase.SearchCriteria;
import com.ecommerce.platform.product.domain.port.outbound.ProductRepository;
import com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence.entity.ProductJpaEntity;
import com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence.mapper.ProductPersistenceMapper;
import com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence.specification.ProductSpecification;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaProductRepository implements ProductRepository {

    private static final String DEFAULT_SORT_FIELD = "createdAt";

    private final SpringDataProductRepository springDataRepository;

    public JpaProductRepository(SpringDataProductRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return springDataRepository.findById(id)
                .map(ProductPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Product> findBySlug(String slug) {
        return springDataRepository.findBySlug(slug)
                .map(ProductPersistenceMapper::toDomain);
    }

    @Override
    public PageResult<Product> search(SearchCriteria criteria) {
        Specification<ProductJpaEntity> spec = buildSpecification(criteria);
        Pageable pageable = buildPageable(criteria.page(), criteria.size(),
                criteria.sortBy(), criteria.sortDirection());

        Page<ProductJpaEntity> page = springDataRepository.findAll(spec, pageable);
        return toPageResult(page);
    }

    @Override
    public PageResult<Product> findByCategoryId(UUID categoryId, int page, int size) {
        Specification<ProductJpaEntity> spec = buildCategorySpec(categoryId);
        Pageable pageable = buildPageable(page, size, DEFAULT_SORT_FIELD, "desc");

        Page<ProductJpaEntity> resultPage = springDataRepository.findAll(spec, pageable);
        return toPageResult(resultPage);
    }

    private Specification<ProductJpaEntity> buildSpecification(SearchCriteria criteria) {
        Specification<ProductJpaEntity> spec = Specification.where(
                ProductSpecification.withStatus(ProductStatus.ACTIVE));

        spec = ProductSpecification.combine(spec, ProductSpecification.withCategoryId(criteria.categoryId()));
        spec = ProductSpecification.combine(spec, ProductSpecification.withPriceRange(criteria.minPrice(), criteria.maxPrice()));
        spec = ProductSpecification.combine(spec, ProductSpecification.withSearchQuery(criteria.query()));

        return spec;
    }

    private Specification<ProductJpaEntity> buildCategorySpec(UUID categoryId) {
        return Specification.where(ProductSpecification.withStatus(ProductStatus.ACTIVE))
                .and(ProductSpecification.withCategoryId(categoryId));
    }

    private Pageable buildPageable(int page, int size, String sortBy, String sortDirection) {
        String sortField = (sortBy != null && !sortBy.isBlank()) ? sortBy : DEFAULT_SORT_FIELD;
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        // Secondary sort by `id` (UUID, always unique) guarantees stable pagination
        // even when the primary field has equal values across rows – e.g. when all
        // products are inserted in a single transaction and share the same createdAt.
        Sort sort = Sort.by(direction, sortField).and(Sort.by(Sort.Direction.ASC, "id"));
        return PageRequest.of(page, size, sort);
    }

    @Override
    public Product save(Product product) {
        ProductJpaEntity entity = ProductPersistenceMapper.toJpaEntity(product);
        ProductJpaEntity saved = springDataRepository.save(entity);
        return ProductPersistenceMapper.toDomain(saved);
    }

    @Override
    public void deleteById(UUID id) {
        springDataRepository.deleteById(id);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return springDataRepository.findBySlug(slug).isPresent();
    }

    private PageResult<Product> toPageResult(Page<ProductJpaEntity> page) {
        List<Product> products = page.getContent().stream()
                .map(ProductPersistenceMapper::toDomain)
                .toList();

        return PageResult.of(products, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }
}
