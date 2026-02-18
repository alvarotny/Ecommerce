package com.ecommerce.platform.cart.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.cart.infrastructure.adapter.outbound.persistence.entity.CartItemJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataCartItemRepository extends JpaRepository<CartItemJpaEntity, UUID> {

    void deleteAllByCartId(UUID cartId);
}
