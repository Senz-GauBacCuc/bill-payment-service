package com.payment.domain.bill;

import java.time.LocalDate;
import java.util.Objects;

import com.payment.domain.common.InvalidAmountException;

/**
 * Bill
 */
public class Bill {

    private final int id;
    private String type;
    private long amount;
    private LocalDate dueDate;
    private BillState state;
    private String provider;

    public Bill(int id, String type, long amount, LocalDate dueDate, String provider) {
        if (id <= 0) {
            throw new IllegalArgumentException("Bill id must be positive.");
        }
        validate(type, amount, dueDate, provider);
        this.id = id;
        this.type = type.trim();
        this.amount = amount;
        this.dueDate = dueDate;
        this.provider = provider.trim();
        this.state = BillState.NOT_PAID;
    }

    public int getId() {
        return id;
    }

    public String getType() {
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
            throw new IllegalStateException("Bill " + id + " is already paid.");
        }
        this.state = BillState.PAID;
    }

    public void update(String type, long amount, LocalDate dueDate, String provider) {
        if (isPaid()) {
            throw new IllegalStateException("Cannot update a paid bill.");
        }
        validate(type, amount, dueDate, provider);
        this.type = type.trim();
        this.amount = amount;
        this.dueDate = dueDate;
        this.provider = provider.trim();
    }

    private void validate(String type, long amount, LocalDate dueDate, String provider) {
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Bill type cannot be null or empty");
        }
        if (amount <= 0) {
            throw new InvalidAmountException("Bill amount must be positive");
        }
        Objects.requireNonNull(dueDate, "Bill due date cannot be null");
        if (provider == null || provider.trim().isEmpty()) {
            throw new IllegalArgumentException("Bill provider cannot be null or empty");
        }
    }

}