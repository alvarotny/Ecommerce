package com.ecommerce.platform.payment.domain.port.inbound;

import com.ecommerce.platform.payment.domain.model.Payment;

import java.util.UUID;

public interface GetPaymentByOrderUseCase {

    Payment getPaymentByOrder(UUID orderId, UUID userId);
}
