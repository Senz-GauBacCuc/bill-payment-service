package com.payment.domain.bill;

import com.payment.domain.common.PaymentException;

public class BillAlreadyPaidException extends PaymentException {
    public BillAlreadyPaidException(String message) {
        super(message);
    }
}
