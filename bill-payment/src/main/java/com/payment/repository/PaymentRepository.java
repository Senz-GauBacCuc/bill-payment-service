package com.payment.repository;

import java.util.List;

import com.payment.domain.payment.Payment;

/**
 * PaymentRepository
 */
public interface PaymentRepository {

    int nextId();

    Payment save(Payment payment);

    List<Payment> findAll();
}