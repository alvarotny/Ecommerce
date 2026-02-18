package com.ecommerce.platform.order.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.order.domain.model.ShippingAddress;
import com.ecommerce.platform.order.domain.port.inbound.CancelOrderUseCase;
import com.ecommerce.platform.order.domain.port.inbound.GetOrderUseCase;
import com.ecommerce.platform.order.domain.port.inbound.ListUserOrdersUseCase;
import com.ecommerce.platform.order.domain.port.inbound.PlaceOrderUseCase;
import com.ecommerce.platform.order.infrastructure.adapter.inbound.web.dto.OrderResponse;
import com.ecommerce.platform.order.infrastructure.adapter.inbound.web.dto.PlaceOrderRequest;
import com.ecommerce.platform.shared.domain.valueobject.PageResult;
import com.ecommerce.platform.shared.infrastructure.security.UserPrincipal;
import com.ecommerce.platform.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/orders")
public class OrderController {

    private final PlaceOrderUseCase placeOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final ListUserOrdersUseCase listUserOrdersUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;

    public OrderController(PlaceOrderUseCase placeOrderUseCase,
                           GetOrderUseCase getOrderUseCase,
                           ListUserOrdersUseCase listUserOrdersUseCase,
                           CancelOrderUseCase cancelOrderUseCase) {
        this.placeOrderUseCase = placeOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.listUserOrdersUseCase = listUserOrdersUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PlaceOrderRequest request) {

        ShippingAddress address = new ShippingAddress(
                request.shippingStreet(),
                request.shippingCity(),
                request.shippingState(),
                request.shippingZipCode(),
                request.shippingCountry()
        );

        Order order = placeOrderUseCase.placeOrder(
                UUID.fromString(principal.getId()), address);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(OrderResponse.from(order)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<OrderResponse>>> listOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageResult<Order> result = listUserOrdersUseCase.listOrders(
                UUID.fromString(principal.getId()), page, size);

        PageResult<OrderResponse> response = PageResult.of(
                result.content().stream().map(OrderResponse::from).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.last()
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId) {

        Order order = getOrderUseCase.getOrder(orderId, UUID.fromString(principal.getId()));
        return ResponseEntity.ok(ApiResponse.success(OrderResponse.from(order)));
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId) {

        Order order = cancelOrderUseCase.cancelOrder(orderId, UUID.fromString(principal.getId()));
        return ResponseEntity.ok(ApiResponse.success(OrderResponse.from(order)));
    }
}
