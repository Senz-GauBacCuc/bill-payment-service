package com.payment.domain.bill;

import com.payment.domain.common.PaymentException;

public class InvalidBillException extends PaymentException {
    public InvalidBillException(String message) {
        super(message);
    }

}
