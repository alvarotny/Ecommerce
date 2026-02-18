package com.ecommerce.platform.order.application;

import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.order.domain.port.inbound.ListUserOrdersUseCase;
import com.ecommerce.platform.order.domain.port.outbound.OrderRepository;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ListUserOrdersService implements ListUserOrdersUseCase {

    private final OrderRepository orderRepository;

    public ListUserOrdersService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public PageResult<Order> listOrders(UUID userId, int page, int size) {
        return orderRepository.findByUserId(userId, page, size);
    }
}
