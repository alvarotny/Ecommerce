package com.ecommerce.platform.order.application;

import com.ecommerce.platform.cart.domain.model.Cart;
import com.ecommerce.platform.cart.domain.model.CartItem;
import com.ecommerce.platform.cart.domain.port.outbound.CartRepository;
import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.order.domain.model.OrderItem;
import com.ecommerce.platform.order.domain.model.ShippingAddress;
import com.ecommerce.platform.order.domain.port.inbound.PlaceOrderUseCase;
import com.ecommerce.platform.order.domain.port.outbound.OrderRepository;
import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PlaceOrderService implements PlaceOrderUseCase {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;

    public PlaceOrderService(OrderRepository orderRepository, CartRepository cartRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
    }

    @Override
    public Order placeOrder(UUID userId, ShippingAddress shippingAddress) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessRuleViolationException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new BusinessRuleViolationException("Cannot place an order with an empty cart");
        }

        List<OrderItem> orderItems = cart.getItems().stream()
                .map(this::toOrderItem)
                .toList();

        Order order = Order.create(userId, shippingAddress, orderItems);
        Order savedOrder = orderRepository.save(order);

        cartRepository.clearItems(cart.getId());

        return savedOrder;
    }

    private OrderItem toOrderItem(CartItem cartItem) {
        return OrderItem.create(
                cartItem.getProductId(),
                cartItem.getProductName(),
                cartItem.getUnitPrice(),
                cartItem.getQuantity()
        );
    }
}
