package com.ecommerce.platform.payment.domain.port.inbound;

import com.ecommerce.platform.payment.domain.model.Payment;
import com.ecommerce.platform.payment.domain.model.PaymentMethod;

import java.util.UUID;

public interface ProcessPaymentUseCase {

    Payment processPayment(UUID orderId, UUID userId, PaymentMethod method);
}
