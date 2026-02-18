package com.ecommerce.platform.payment.domain.exception;

import com.ecommerce.platform.shared.domain.exception.ResourceNotFoundException;

public class PaymentNotFoundException extends ResourceNotFoundException {

    public PaymentNotFoundException(String identifier) {
        super("Payment", identifier);
    }
}
