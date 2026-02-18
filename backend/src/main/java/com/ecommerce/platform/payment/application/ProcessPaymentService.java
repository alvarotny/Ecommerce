package com.ecommerce.platform.payment.application;

import com.ecommerce.platform.order.domain.exception.OrderNotFoundException;
import com.ecommerce.platform.order.domain.model.Order;
import com.ecommerce.platform.order.domain.port.outbound.OrderRepository;
import com.ecommerce.platform.payment.domain.model.Payment;
import com.ecommerce.platform.payment.domain.model.PaymentMethod;
import com.ecommerce.platform.payment.domain.port.inbound.ProcessPaymentUseCase;
import com.ecommerce.platform.payment.domain.port.outbound.PaymentRepository;
import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class ProcessPaymentService implements ProcessPaymentUseCase {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public ProcessPaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public Payment processPayment(UUID orderId, UUID userId, PaymentMethod method) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId.toString()));

        if (paymentRepository.existsByOrderId(orderId)) {
            throw new BusinessRuleViolationException("Payment already exists for this order");
        }

        Payment payment = Payment.create(orderId, order.getTotalAmount(), method);

        // Simulated payment gateway: auto-complete with a generated transaction reference
        String transactionRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        payment.markAsCompleted(transactionRef);

        Payment savedPayment = paymentRepository.save(payment);

        // Update order status to PAID
        order.markAsPaid();
        orderRepository.save(order);

        return savedPayment;
    }
}
