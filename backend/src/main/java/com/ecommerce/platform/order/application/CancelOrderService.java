package com.ecommerce.platform.order.application;

import com.ecommerce.platform.order.domain.exception.OrderNotFoundException;
import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.order.domain.port.inbound.CancelOrderUseCase;
import com.ecommerce.platform.order.domain.port.outbound.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class CancelOrderService implements CancelOrderUseCase {

    private final OrderRepository orderRepository;

    public CancelOrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order cancelOrder(UUID orderId, UUID userId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId.toString()));

        order.cancel();
        return orderRepository.save(order);
    }
}
