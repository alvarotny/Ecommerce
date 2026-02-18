package com.ecommerce.platform.order.domain.model;

import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Order {

    private UUID id;
    private UUID userId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private ShippingAddress shippingAddress;
    private List<OrderItem> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Order() {
        this.items = new ArrayList<>();
    }

    public static Order create(UUID userId, ShippingAddress shippingAddress, List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessRuleViolationException("An order must contain at least one item");
        }

        Order order = new Order();
        order.userId = userId;
        order.status = OrderStatus.PENDING;
        order.shippingAddress = shippingAddress;
        order.items = new ArrayList<>(items);
        order.totalAmount = order.calculateTotal();
        return order;
    }

    public static Order reconstitute(UUID id, UUID userId, OrderStatus status,
                                     BigDecimal totalAmount, ShippingAddress shippingAddress,
                                     List<OrderItem> items,
                                     LocalDateTime createdAt, LocalDateTime updatedAt) {
        Order order = new Order();
        order.id = id;
        order.userId = userId;
        order.status = status;
        order.totalAmount = totalAmount;
        order.shippingAddress = shippingAddress;
        order.items = new ArrayList<>(items);
        order.createdAt = createdAt;
        order.updatedAt = updatedAt;
        return order;
    }

    public void cancel() {
        if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
            throw new BusinessRuleViolationException("Cannot cancel an order that has been shipped or delivered");
        }
        this.status = OrderStatus.CANCELLED;
    }

    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new BusinessRuleViolationException("Only pending orders can be confirmed");
        }
        this.status = OrderStatus.CONFIRMED;
    }

    public void markAsPaid() {
        if (status != OrderStatus.PENDING && status != OrderStatus.CONFIRMED) {
            throw new BusinessRuleViolationException("Order must be pending or confirmed to be marked as paid");
        }
        this.status = OrderStatus.PAID;
    }

    private BigDecimal calculateTotal() {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public ShippingAddress getShippingAddress() { return shippingAddress; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
