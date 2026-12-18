package com.payment.domain.bill;

import com.payment.domain.common.PaymentException;

/**
 * BillNotFoundException
 */
public class BillNotFoundException extends PaymentException {
    public BillNotFoundException(int billId) {
        super("Bill not found: " + billId);
    }
}