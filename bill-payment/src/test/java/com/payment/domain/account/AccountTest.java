
package com.payment.domain.account;

import com.payment.domain.common.InvalidAmountException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * AccountTest
 */
class AccountTest {

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account();
    }

    @Test
    void newAccountStartsWithZeroBalance() {
        assertEquals(0L, account.getBalance());

    }

    @Test
    void cashInRejectsZeroOrNegativeAmount() {
        assertThrows(InvalidAmountException.class, () -> account.cashIn(0L));
        assertThrows(InvalidAmountException.class, () -> account.cashIn(-100L));
        assertEquals(0L, account.getBalance());
    }

    @Test
    void debitReducesBalanceWhenFundsAreSufficient() {
        account.cashIn(1_000_000L);

        account.debit(200_000L);
        assertEquals(800_000L, account.getBalance());

        // Edge case: trừ đúng hết số dư còn lại
        account.debit(800_000L);
        assertEquals(0L, account.getBalance());
    }

    @Test
    void debitThrowsWhenFundsAreInsufficientAndLeavesBalanceUnchanged() {
        account.cashIn(500_000L);

        assertThrows(InsufficientFundException.class, () -> account.debit(500_001L));
        assertEquals(500_000L, account.getBalance());
    }

    @Test
    void debitRejectsZeroOrNegativeAmount() {
        account.cashIn(500_000L);

        assertThrows(InvalidAmountException.class, () -> account.debit(0L));
        assertThrows(InvalidAmountException.class, () -> account.debit(-50L));
        assertEquals(500_000L, account.getBalance());
    }

    @Test
    void hasSufficientFundsReflectsCurrentBalance() {
        account.cashIn(500_000L);

        assertTrue(account.hasSufficientFunds(500_000L));
        assertTrue(account.hasSufficientFunds(100_000L));
        assertTrue(account.hasSufficientFunds(0L));
        assertFalse(account.hasSufficientFunds(500_001L));
        assertFalse(account.hasSufficientFunds(-1L));
    }

    @Test
    void cashInIncreasesBalance() {
        account.cashIn(1_000_000L);
        assertEquals(1_000_000L, account.getBalance());

        account.cashIn(500_000L);
        assertEquals(1_500_000L, account.getBalance());
    }

    @Test
    void cashInThrowsWhenBalanceOverflows() {
        account.cashIn(Long.MAX_VALUE);

        assertThrows(InvalidAmountException.class, () -> account.cashIn(1L));
        assertEquals(Long.MAX_VALUE, account.getBalance());
    }
}