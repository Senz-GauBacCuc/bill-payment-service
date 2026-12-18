package com.payment.domain.bill;

import com.payment.domain.common.InvalidAmountException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class BillTest {
    private static final LocalDate DUE_DATE = LocalDate.of(2020, 10, 25);

    @Test
    void newBillStartsAsNotPaidWithTrimmedFields() {
        Bill bill = new Bill(1, " ELECTRIC ", 200_000L, DUE_DATE, " EVN HCMC ");

        assertEquals(1, bill.getId());
        assertEquals("ELECTRIC", bill.getType());
        assertEquals(200_000L, bill.getAmount());
        assertEquals(DUE_DATE, bill.getDueDate());
        assertEquals("EVN HCMC", bill.getProvider());
        assertEquals(BillState.NOT_PAID, bill.getState());
        assertFalse(bill.isPaid());
    }

    @Test
    void constructorRejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> new Bill(0, "ELECTRIC", 200_000L, DUE_DATE, "EVN HCMC"));
        assertThrows(IllegalArgumentException.class,
                () -> new Bill(1, "  ", 200_000L, DUE_DATE, "EVN HCMC"));
        assertThrows(InvalidAmountException.class,
                () -> new Bill(1, "ELECTRIC", 0L, DUE_DATE, "EVN HCMC"));
        assertThrows(NullPointerException.class,
                () -> new Bill(1, "ELECTRIC", 200_000L, null, "EVN HCMC"));
        assertThrows(IllegalArgumentException.class,
                () -> new Bill(1, "ELECTRIC", 200_000L, DUE_DATE, ""));
    }

    @Test
    void markAsPaidTransitionsStateAndRejectsDuplicatePayment() {
        Bill bill = new Bill(1, "ELECTRIC", 200_000L, DUE_DATE, "EVN HCMC");

        bill.markAsPaid();
        assertTrue(bill.isPaid());
        assertEquals(BillState.PAID, bill.getState());

        assertThrows(IllegalStateException.class, bill::markAsPaid);
    }

    @Test
    void updateModifiesFieldsWhenNotPaidAndRejectsWhenPaid() {
        Bill bill = new Bill(1, "ELECTRIC", 200_000L, DUE_DATE, "EVN HCMC");
        LocalDate newDate = LocalDate.of(2020, 11, 1);

        bill.update("WATER", 175_000L, newDate, "SAVACO HCMC");
        assertEquals("WATER", bill.getType());
        assertEquals(175_000L, bill.getAmount());
        assertEquals(newDate, bill.getDueDate());
        assertEquals("SAVACO HCMC", bill.getProvider());

        bill.markAsPaid();
        assertThrows(IllegalStateException.class,
                () -> bill.update("INTERNET", 800_000L, newDate, "VNPT"));
    }
}
