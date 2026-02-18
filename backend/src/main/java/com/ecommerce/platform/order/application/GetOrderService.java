package com.ecommerce.platform.order.application;

import com.ecommerce.platform.order.domain.exception.OrderNotFoundException;
import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.order.domain.port.inbound.GetOrderUseCase;
import com.ecommerce.platform.order.domain.port.outbound.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetOrderService implements GetOrderUseCase {

    private final OrderRepository orderRepository;

    public GetOrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order getOrder(UUID orderId, UUID userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId.toString()));
    }
}
