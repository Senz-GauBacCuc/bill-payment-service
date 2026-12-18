package com.payment.domain.bill;

/**
 * BillNotFoundException
 */
public class BillNotFoundException extends RuntimeException {
    public BillNotFoundException(int billId) {
        super("Bill not found: " + billId);
    }
}