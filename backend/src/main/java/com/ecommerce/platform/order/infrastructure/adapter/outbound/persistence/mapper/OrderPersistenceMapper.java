package com.ecommerce.platform.order.infrastructure.adapter.outbound.persistence.mapper;

import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.order.domain.model.OrderItem;
import com.ecommerce.platform.order.domain.model.OrderStatus;
import com.ecommerce.platform.order.domain.model.ShippingAddress;
import com.ecommerce.platform.order.infrastructure.adapter.outbound.persistence.entity.OrderItemJpaEntity;
import com.ecommerce.platform.order.infrastructure.adapter.outbound.persistence.entity.OrderJpaEntity;

import java.util.List;

public final class OrderPersistenceMapper {

    private OrderPersistenceMapper() {
    }

    public static Order toDomain(OrderJpaEntity entity) {
        ShippingAddress address = new ShippingAddress(
                entity.getShippingStreet(),
                entity.getShippingCity(),
                entity.getShippingState(),
                entity.getShippingZipCode(),
                entity.getShippingCountry()
        );

        List<OrderItem> items = entity.getItems().stream()
                .map(OrderPersistenceMapper::toOrderItemDomain)
                .toList();

        return Order.reconstitute(
                entity.getId(),
                entity.getUserId(),
                OrderStatus.valueOf(entity.getStatus()),
                entity.getTotalAmount(),
                address,
                items,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static OrderJpaEntity toEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setId(order.getId());
        entity.setUserId(order.getUserId());
        entity.setStatus(order.getStatus().name());
        entity.setTotalAmount(order.getTotalAmount());
        entity.setShippingStreet(order.getShippingAddress().street());
        entity.setShippingCity(order.getShippingAddress().city());
        entity.setShippingState(order.getShippingAddress().state());
        entity.setShippingZipCode(order.getShippingAddress().zipCode());
        entity.setShippingCountry(order.getShippingAddress().country());

        List<OrderItemJpaEntity> itemEntities = order.getItems().stream()
                .map(item -> toOrderItemEntity(item, entity))
                .toList();
        entity.setItems(itemEntities);

        return entity;
    }

    private static OrderItem toOrderItemDomain(OrderItemJpaEntity entity) {
        return OrderItem.reconstitute(
                entity.getId(),
                entity.getOrder().getId(),
                entity.getProductId(),
                entity.getProductName(),
                entity.getUnitPrice(),
                entity.getQuantity(),
                entity.getSubtotal()
        );
    }

    private static OrderItemJpaEntity toOrderItemEntity(OrderItem item, OrderJpaEntity orderEntity) {
        OrderItemJpaEntity entity = new OrderItemJpaEntity();
        entity.setId(item.getId());
        entity.setOrder(orderEntity);
        entity.setProductId(item.getProductId());
        entity.setProductName(item.getProductName());
        entity.setUnitPrice(item.getUnitPrice());
        entity.setQuantity(item.getQuantity());
        entity.setSubtotal(item.getSubtotal());
        return entity;
    }
}
