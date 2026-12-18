package com.payment.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import com.payment.domain.bill.Bill;
import com.payment.domain.bill.BillAlreadyPaidException;
import com.payment.domain.bill.BillNotFoundException;
import com.payment.domain.bill.BillType;
import com.payment.repository.BillRepository;

/**
 * BillService
 */
public class BillService {

    private final BillRepository billRepository;

    public BillService(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    public Bill createBill(BillType type, long amount, LocalDate dueDate, String provider) {
        int id = billRepository.nextId();
        Bill bill = new Bill(id, type, amount, dueDate, provider);
        return billRepository.save(bill);
    }

    public Bill getBill(int id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new BillNotFoundException(id));
    }

    public Bill updateBill(int id, BillType type, long amount, LocalDate dueDate, String provider) {
        Bill bill = getBill(id);
        bill.update(type, amount, dueDate, provider);
        return billRepository.save(bill);
    }

    public void deleteBill(int id) {
        Bill bill = getBill(id);
        if (bill.isPaid()) {
            throw new BillAlreadyPaidException("Cannot delete a paid bill: " + id);
        }
        billRepository.deleteById(id);
    }

    public List<Bill> listBills() {
        return billRepository.findAll();
    }

    public List<Bill> listUnpaidBillsByDueDate() {
        return billRepository.findAll().stream()
                .filter(bill -> !bill.isPaid())
                .sorted(Comparator.comparing(Bill::getDueDate).thenComparingInt(Bill::getId))
                .toList();
    }

    public List<Bill> searchByProvider(String provider) {
        if (provider == null || provider.isBlank()) {
            return List.of();
        }
        String keyword = provider.trim();
        return billRepository.findAll().stream()
                .filter(bill -> bill.getProvider().equalsIgnoreCase(keyword))
                .toList();
    }
}