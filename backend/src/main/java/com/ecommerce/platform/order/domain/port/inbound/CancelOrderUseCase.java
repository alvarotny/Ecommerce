package com.ecommerce.platform.order.domain.port.inbound;

import com.ecommerce.platform.order.domain.model.Order;

import java.util.UUID;

public interface CancelOrderUseCase {

    Order cancelOrder(UUID orderId, UUID userId);
}
