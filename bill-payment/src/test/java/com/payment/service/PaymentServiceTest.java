package com.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.payment.domain.account.Account;
import com.payment.domain.bill.Bill;
import com.payment.domain.bill.BillType;
import com.payment.domain.payment.Payment;
import com.payment.domain.payment.PaymentState;
import com.payment.repository.InMemoryBillRepository;
import com.payment.repository.InMemoryPaymentRepository;

/**
 * PaymentServiceTest
 */
class PaymentServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2020, 10, 25);

    private Account account;
    private BillService billService;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        account = new Account();
        InMemoryBillRepository billRepo = new InMemoryBillRepository();
        InMemoryPaymentRepository paymentRepo = new InMemoryPaymentRepository();
        Clock fixedClock = Clock.fixed(Instant.parse("2020-10-25T00:00:00Z"), ZoneId.of("UTC"));

        billService = new BillService(billRepo);
        paymentService = new PaymentService(account, billRepo, paymentRepo, fixedClock);
    }

    @Test
    void paySingleBillDeductsBalanceMarksBillPaidAndRecordsPayment() {
        account.cashIn(1_000_000L);
        Bill electric = billService.createBill(BillType.ELECTRIC, 200_000L, LocalDate.of(2020, 10, 25), "EVN HCMC");

        List<Payment> payments = paymentService.payBills(List.of(electric.getId()));

        assertEquals(800_000L, account.getBalance());
        assertTrue(electric.isPaid());
        assertEquals(1, payments.size());
        assertEquals(PaymentState.PROCESSED, payments.get(0).getState());
        assertEquals(TODAY, payments.get(0).getPaymentDate());
        assertEquals(electric.getId(), payments.get(0).getBillId());
    }

    @Test
    void payMultipleBillsPrioritizesEarliestDueDate() {
        account.cashIn(1_000_000L);
        Bill late = billService.createBill(BillType.INTERNET, 800_000L, LocalDate.of(2020, 11, 30), "VNPT");
        Bill early = billService.createBill(BillType.WATER, 175_000L, LocalDate.of(2020, 10, 30), "SAVACO HCMC");

        List<Payment> payments = paymentService.payBills(List.of(late.getId(), early.getId()));

        assertEquals(25_000L, account.getBalance());
        assertEquals(List.of(early.getId(), late.getId()),
                payments.stream().map(Payment::getBillId).toList());
        assertEquals(2, paymentService.listPayments().size());
    }
}