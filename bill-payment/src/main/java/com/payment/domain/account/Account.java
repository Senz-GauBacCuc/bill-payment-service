package com.payment.domain.account;

import com.payment.domain.common.InvalidAmountException;

public class Account {

    private long balance;

    public Account() {
        this.balance = 0;
    }

    public long getBalance() {
        return balance;
    }

    public void cashIn(long amount) {
        validateAmountPositive(amount);
        if (amount > Long.MAX_VALUE - this.balance) {
            throw new InvalidAmountException("Balance overflow when adding amount: " + amount);
        }
        this.balance += amount;
    }

    public void debit(long amount) {
        validateAmountPositive(amount);
        if (!hasSufficientFunds(amount)) {
            throw new InsufficientFundException("Insufficient balance");
        }
        this.balance -= amount;
    }

    public boolean hasSufficientFunds(long amount) {
        return amount >= 0 && this.balance >= amount;
    }

    private void validateAmountPositive(long amount) {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0");
        }
    }

}
