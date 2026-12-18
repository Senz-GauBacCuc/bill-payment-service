package com.payment.domain.common;

public class InvalidAmountException extends PaymentException {
    public InvalidAmountException(String message) {
        super(message);
    }
}
