package com.payment.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.payment.domain.bill.Bill;
import com.payment.domain.bill.BillState;

/**
 * InMemoryBillRepository
 */
public class InMemoryBillRepository implements BillRepository {

    private final Map<Integer, Bill> billMap = new LinkedHashMap<>();
    private int sequence = 0;

    @Override
    public int nextId() {
        return ++sequence;
    }

    @Override
    public Bill save(Bill bill) {
        billMap.put(bill.getId(), bill);
        return bill;
    }

    @Override
    public Optional<Bill> findById(int id) {
        return Optional.ofNullable(billMap.get(id));
    }

    @Override
    public List<Bill> findByState(BillState state) {
        return billMap.values().stream()
                .filter(bill -> bill.getState() == state)
                .collect(Collectors.toList());
    }

    @Override
    public List<Bill> findByDueDate(LocalDate dueDate) {
        return billMap.values().stream()
                .filter(bill -> bill.getDueDate().equals(dueDate))
                .collect(Collectors.toList());
    }

    @Override
    public List<Bill> findByType(String type) {
        return billMap.values().stream()
                .filter(bill -> bill.getType().equals(type))
                .collect(Collectors.toList());
    }

    @Override
    public List<Bill> findByProvider(String provider) {
        return billMap.values().stream()
                .filter(bill -> bill.getProvider().equals(provider))
                .collect(Collectors.toList());
    }

    @Override
    public List<Bill> findAll() {
        return new ArrayList<>(billMap.values());
    }

    @Override
    public boolean deleteById(int id) {
        return billMap.remove(id) != null;
    }

    @Override
    public void update(Bill bill) {
        if (bill == null) {
            throw new IllegalArgumentException("Bill cannot be null.");
        }
        if (bill.getId() <= 0) {
            throw new IllegalArgumentException("Invalid bill id.");
        }
        if (!billMap.containsKey(bill.getId())) {
            throw new IllegalArgumentException("Bill not found.");
        }
        billMap.put(bill.getId(), bill);
    }

}