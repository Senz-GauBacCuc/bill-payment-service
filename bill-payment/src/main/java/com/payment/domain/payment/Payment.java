package com.payment.domain.payment;

import java.time.LocalDate;
import java.util.Objects;

import com.payment.domain.common.InvalidAmountException;

/**
 * Payment
 */
public class Payment {

    private final int id;
    private final long amount;
    private LocalDate paymentDate;
    private PaymentState state;
    private final int billId;

    public Payment(int id, long amount, LocalDate paymentDate, PaymentState state, int billId) {
        if (id <= 0) {
            throw new IllegalArgumentException("Payment id must be positive.");
        }
        if (amount <= 0) {
            throw new InvalidAmountException("Payment amount must be positive.");
        }
        Objects.requireNonNull(paymentDate, "Payment date cannot be null.");
        Objects.requireNonNull(state, "Payment state cannot be null.");
        if (billId <= 0) {
            throw new IllegalArgumentException("Bill id must be positive.");
        }
        this.id = id;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.state = state;
        this.billId = billId;
    }

    // Getters
    public int getId() {
        return id;
    }

    public long getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public PaymentState getState() {
        return state;
    }

    public int getBillId() {
        return billId;
    }

    public boolean isPending() {
        return state == PaymentState.PENDING;
    }

    public void markAsProcessed(LocalDate processedDate) {
        Objects.requireNonNull(processedDate, "Processed date cannot be null");
        if (!isPending()) {
            throw new IllegalStateException("Payment " + id + " is already processed");
        }
        this.paymentDate = processedDate;
        this.state = PaymentState.PROCESSED;
    }
}