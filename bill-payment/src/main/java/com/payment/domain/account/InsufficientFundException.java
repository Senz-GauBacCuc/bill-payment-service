package com.payment.domain.account;

import com.payment.domain.common.PaymentException;

public class InsufficientFundException extends PaymentException {
    public InsufficientFundException(String message) {
        super(message);
    }
}
