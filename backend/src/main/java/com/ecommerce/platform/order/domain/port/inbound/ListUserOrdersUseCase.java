package com.ecommerce.platform.order.domain.port.inbound;

import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;

import java.util.UUID;

public interface ListUserOrdersUseCase {

    PageResult<Order> listOrders(UUID userId, int page, int size);
}
