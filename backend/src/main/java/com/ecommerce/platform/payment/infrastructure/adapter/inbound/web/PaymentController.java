package com.ecommerce.platform.payment.infrastructure.adapter.inbound.web;

import com.ecommerce.platform.payment.domain.model.Payment;
import com.ecommerce.platform.payment.domain.model.PaymentMethod;
import com.ecommerce.platform.payment.domain.port.inbound.GetPaymentByOrderUseCase;
import com.ecommerce.platform.payment.domain.port.inbound.ProcessPaymentUseCase;
import com.ecommerce.platform.payment.infrastructure.adapter.inbound.web.dto.PaymentResponse;
import com.ecommerce.platform.payment.infrastructure.adapter.inbound.web.dto.ProcessPaymentRequest;
import com.ecommerce.platform.shared.infrastructure.security.UserPrincipal;
import com.ecommerce.platform.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/payments")
public class PaymentController {

    private final ProcessPaymentUseCase processPaymentUseCase;
    private final GetPaymentByOrderUseCase getPaymentByOrderUseCase;

    public PaymentController(ProcessPaymentUseCase processPaymentUseCase,
                             GetPaymentByOrderUseCase getPaymentByOrderUseCase) {
        this.processPaymentUseCase = processPaymentUseCase;
        this.getPaymentByOrderUseCase = getPaymentByOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProcessPaymentRequest request) {

        PaymentMethod method = PaymentMethod.valueOf(request.method());

        Payment payment = processPaymentUseCase.processPayment(
                request.orderId(),
                UUID.fromString(principal.getId()),
                method
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(PaymentResponse.from(payment)));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId) {

        Payment payment = getPaymentByOrderUseCase.getPaymentByOrder(
                orderId, UUID.fromString(principal.getId()));

        return ResponseEntity.ok(ApiResponse.success(PaymentResponse.from(payment)));
    }
}
