package com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.product.infrastructure.adapter.outbound.persistence.entity.ProductJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataProductRepository
        extends JpaRepository<ProductJpaEntity, UUID>, JpaSpecificationExecutor<ProductJpaEntity> {

    Optional<ProductJpaEntity> findBySlug(String slug);
}
