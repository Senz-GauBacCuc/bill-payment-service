package com.payment.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.payment.domain.bill.Bill;
import com.payment.domain.bill.BillState;

/**
 * BillRepository
 */
public interface BillRepository {

    int nextId();

    Bill save(Bill bill);

    Optional<Bill> findById(int id);

    List<Bill> findByState(BillState state);

    List<Bill> findByDueDate(LocalDate dueDate);

    List<Bill> findByType(String type);

    List<Bill> findByProvider(String provider);

    List<Bill> findAll();

    boolean deleteById(int id);

    void update(Bill bill);

}