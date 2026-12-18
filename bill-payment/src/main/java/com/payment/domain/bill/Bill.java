package com.payment.domain.bill;

import java.time.LocalDate;
import java.util.Objects;

import com.payment.domain.common.InvalidAmountException;

/**
 * Bill
 */
public class Bill {

    private final int id;
    private BillType type;
    private long amount;
    private LocalDate dueDate;
    private BillState state;
    private String provider;

    public Bill(int id, BillType type, long amount, LocalDate dueDate, String provider) {
        if (id <= 0) {
            throw new IllegalArgumentException("Bill id must be positive.");
        }
        validate(type, amount, dueDate, provider);
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.dueDate = dueDate;
        this.provider = provider.trim();
        this.state = BillState.NOT_PAID;
    }

    public int getId() {
        return id;
    }

    public BillType getType() {
        return type;
    }

    public long getAmount() {
        return amount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public BillState getState() {
        return state;
    }

    public String getProvider() {
        return provider;
    }

    public boolean isPaid() {
        return state == BillState.PAID;
    }

    public void markAsPaid() {
        if (isPaid()) {
            throw new BillAlreadyPaidException("Bill " + id + " is already paid.");
        }
        this.state = BillState.PAID;
    }

    public void update(BillType type, long amount, LocalDate dueDate, String provider) {
        if (isPaid()) {
            throw new BillAlreadyPaidException("Cannot update a paid bill.");
        }
        validate(type, amount, dueDate, provider);
        this.type = type;
        this.amount = amount;
        this.dueDate = dueDate;
        this.provider = provider.trim();
    }

    private void validate(BillType type, long amount, LocalDate dueDate, String provider) {
        Objects.requireNonNull(type, "Bill type cannot be null");
        if (amount <= 0) {
            throw new InvalidAmountException("Bill amount must be positive");
        }
        Objects.requireNonNull(dueDate, "Bill due date cannot be null");
        if (provider == null || provider.trim().isEmpty()) {
            throw new InvalidBillException("Bill provider cannot be null or empty");
        }
    }

}