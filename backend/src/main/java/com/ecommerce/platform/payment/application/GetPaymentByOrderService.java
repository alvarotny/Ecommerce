package com.ecommerce.platform.payment.application;

import com.ecommerce.platform.order.domain.exception.OrderNotFoundException;
import com.ecommerce.platform.order.domain.port.outbound.OrderRepository;
import com.ecommerce.platform.payment.domain.exception.PaymentNotFoundException;
import com.ecommerce.platform.payment.domain.model.Payment;
import com.ecommerce.platform.payment.domain.port.inbound.GetPaymentByOrderUseCase;
import com.ecommerce.platform.payment.domain.port.outbound.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetPaymentByOrderService implements GetPaymentByOrderUseCase {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public GetPaymentByOrderService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public Payment getPaymentByOrder(UUID orderId, UUID userId) {
        // Verify the order belongs to this user
        orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId.toString()));

        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentNotFoundException("order:" + orderId));
    }
}
