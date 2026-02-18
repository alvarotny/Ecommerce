package com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence.specification;

import com.ecommerce.platform.product.domain.model.ProductStatus;
import com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence.entity.ProductJpaEntity;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.UUID;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<ProductJpaEntity> withCategoryId(UUID categoryId) {
        if (categoryId == null) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("categoryId"), categoryId);
    }

    public static Specification<ProductJpaEntity> withPriceRange(BigDecimal minPrice,
                                                                  BigDecimal maxPrice) {
        return (root, query, criteriaBuilder) -> {
            if (minPrice != null && maxPrice != null) {
                return criteriaBuilder.between(root.get("price"), minPrice, maxPrice);
            }
            if (minPrice != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice);
            }
            if (maxPrice != null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice);
            }
            return null;
        };
    }

    public static Specification<ProductJpaEntity> withStatus(ProductStatus status) {
        if (status == null) {
            return null;
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("status"), status.name());
    }

    public static Specification<ProductJpaEntity> withSearchQuery(String searchQuery) {
        if (searchQuery == null || searchQuery.isBlank()) {
            return null;
        }
        String likePattern = "%" + searchQuery.toLowerCase() + "%";

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), likePattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), likePattern)
                );
    }

    public static Specification<ProductJpaEntity> combine(Specification<ProductJpaEntity> base,
                                                           Specification<ProductJpaEntity> additional) {
        if (additional == null) {
            return base;
        }
        return base == null ? Specification.where(additional) : base.and(additional);
    }
}
