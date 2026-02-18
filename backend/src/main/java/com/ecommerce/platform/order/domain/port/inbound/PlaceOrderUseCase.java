package com.ecommerce.platform.order.domain.port.inbound;

import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.order.domain.model.ShippingAddress;

import java.util.UUID;

public interface PlaceOrderUseCase {

    Order placeOrder(UUID userId, ShippingAddress shippingAddress);
}
