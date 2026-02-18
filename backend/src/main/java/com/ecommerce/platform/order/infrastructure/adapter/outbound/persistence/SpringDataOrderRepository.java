package com.ecommerce.platform.order.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.order.infrastructure.adapter.outbound.persistence.entity.OrderJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataOrderRepository extends JpaRepository<OrderJpaEntity, UUID> {

    Optional<OrderJpaEntity> findByIdAndUserId(UUID id, UUID userId);

    Page<OrderJpaEntity> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
