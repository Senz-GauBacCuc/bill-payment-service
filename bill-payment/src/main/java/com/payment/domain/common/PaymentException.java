package com.payment.domain.common;

public abstract class PaymentException extends RuntimeException {
    protected PaymentException(String message) {
        super(message);
    }
}