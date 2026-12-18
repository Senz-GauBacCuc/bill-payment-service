package com.payment.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.payment.domain.account.Account;
import com.payment.domain.account.InsufficientFundException;
import com.payment.domain.bill.Bill;
import com.payment.domain.bill.BillAlreadyPaidException;
import com.payment.domain.bill.BillNotFoundException;
import com.payment.domain.payment.Payment;
import com.payment.domain.payment.PaymentState;
import com.payment.repository.BillRepository;
import com.payment.repository.PaymentRepository;

/**
 * PaymentService
 */
public class PaymentService {

    private final Account account;
    private final BillRepository billRepository;
    private final PaymentRepository paymentRepository;
    private final Clock clock;

    public PaymentService(Account account, BillRepository billRepository, PaymentRepository paymentRepository,
            Clock clock) {
        this.account = Objects.requireNonNull(account);
        this.billRepository = Objects.requireNonNull(billRepository);
        this.paymentRepository = Objects.requireNonNull(paymentRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    public List<Payment> payBills(List<Integer> billIds) {
        if (billIds == null || billIds.isEmpty()) {
            throw new IllegalArgumentException("At least one bill id is required.");
        }

        List<Bill> bills = billIds.stream()
                .distinct()
                .map(id -> billRepository.findById(id)
                        .orElseThrow(() -> new BillNotFoundException(id)))
                .sorted(Comparator.comparing(Bill::getDueDate).thenComparingInt(Bill::getId))
                .toList();

        long totalAmount = 0L;
        for (Bill bill : bills) {
            if (bill.isPaid()) {
                throw new BillAlreadyPaidException("Bill " + bill.getId() + " is already paid.");
            }
            totalAmount = Math.addExact(totalAmount, bill.getAmount());
        }

        if (!account.hasSufficientFunds(totalAmount)) {
            throw new InsufficientFundException("Sorry! Not enough fund to proceed with payment.");
        }

        LocalDate today = LocalDate.now(clock);
        List<Payment> processedPayments = new ArrayList<>();
        for (Bill bill : bills) {
            account.debit(bill.getAmount());
            bill.markAsPaid();
            billRepository.save(bill);

            Payment payment = new Payment(
                    paymentRepository.nextId(),
                    bill.getAmount(),
                    today,
                    PaymentState.PROCESSED,
                    bill.getId());
            processedPayments.add(paymentRepository.save(payment));
        }

        return processedPayments;
    }

    public List<Payment> listPayments() {
        return paymentRepository.findAll();
    }
}