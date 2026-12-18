package com.payment.domain.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.payment.domain.common.InvalidAmountException;

/**
 * PaymentTest
 */
class PaymentTest {

    private static final LocalDate PAYMENT_DATE = LocalDate.of(2020, 10, 25);

    @Test
    void createsValidPayment() {
        Payment payment = new Payment(1, 200_000L, PAYMENT_DATE, PaymentState.PENDING, 1);

        assertEquals(1, payment.getId());
        assertEquals(200_000L, payment.getAmount());
        assertEquals(PAYMENT_DATE, payment.getPaymentDate());
        assertEquals(PaymentState.PENDING, payment.getState());
        assertEquals(1, payment.getBillId());
        assertTrue(payment.isPending());
    }

    @Test
    void constructorRejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> new Payment(0, 200_000L, PAYMENT_DATE, PaymentState.PROCESSED, 1));
        assertThrows(InvalidAmountException.class,
                () -> new Payment(1, 0L, PAYMENT_DATE, PaymentState.PROCESSED, 1));
        assertThrows(NullPointerException.class,
                () -> new Payment(1, 200_000L, null, PaymentState.PROCESSED, 1));
        assertThrows(NullPointerException.class,
                () -> new Payment(1, 200_000L, PAYMENT_DATE, null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Payment(1, 200_000L, PAYMENT_DATE, PaymentState.PROCESSED, 0));
    }

}