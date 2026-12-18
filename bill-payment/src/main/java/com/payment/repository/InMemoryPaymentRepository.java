package com.payment.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.payment.domain.payment.Payment;

/**
 * InMemoryPaymentRepository
 */
public class InMemoryPaymentRepository implements PaymentRepository {

    private final Map<Integer, Payment> storage = new LinkedHashMap<>();
    private int sequence = 0;

    @Override
    public int nextId() {
        return ++sequence;
    }

    @Override
    public Payment save(Payment payment) {
        storage.put(payment.getId(), payment);
        return payment;
    }

    @Override
    public List<Payment> findAll() {
        return new ArrayList<>(storage.values());
    }
}