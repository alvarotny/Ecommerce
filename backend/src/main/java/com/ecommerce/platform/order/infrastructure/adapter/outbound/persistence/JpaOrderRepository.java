package com.ecommerce.platform.order.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.order.domain.port.outbound.OrderRepository;
import com.ecommerce.platform.order.infrastructure.adapter.outbound.persistence.entity.OrderJpaEntity;
import com.ecommerce.platform.order.infrastructure.adapter.outbound.persistence.mapper.OrderPersistenceMapper;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaOrderRepository implements OrderRepository {

    private final SpringDataOrderRepository springDataRepository;

    public JpaOrderRepository(SpringDataOrderRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity = OrderPersistenceMapper.toEntity(order);
        OrderJpaEntity saved = springDataRepository.save(entity);
        return OrderPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Order> findById(UUID orderId) {
        return springDataRepository.findById(orderId)
                .map(OrderPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Order> findByIdAndUserId(UUID orderId, UUID userId) {
        return springDataRepository.findByIdAndUserId(orderId, userId)
                .map(OrderPersistenceMapper::toDomain);
    }

    @Override
    public PageResult<Order> findByUserId(UUID userId, int page, int size) {
        Page<OrderJpaEntity> resultPage = springDataRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));

        List<Order> orders = resultPage.getContent().stream()
                .map(OrderPersistenceMapper::toDomain)
                .toList();

        return PageResult.of(orders, resultPage.getNumber(), resultPage.getSize(),
                resultPage.getTotalElements(), resultPage.getTotalPages(), resultPage.isLast());
    }
}
