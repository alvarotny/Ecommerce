package com.ecommerce.platform.cart.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.cart.infrastructure.adapter.outbound.persistence.entity.CartJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataCartRepository extends JpaRepository<CartJpaEntity, UUID> {

    Optional<CartJpaEntity> findByUserId(UUID userId);
}
