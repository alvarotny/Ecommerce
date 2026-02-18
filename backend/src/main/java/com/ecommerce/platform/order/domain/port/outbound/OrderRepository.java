package com.ecommerce.platform.order.domain.port.outbound;

import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(UUID orderId);

    Optional<Order> findByIdAndUserId(UUID orderId, UUID userId);

    PageResult<Order> findByUserId(UUID userId, int page, int size);
}
