package com.payment.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.payment.domain.account.Account;
import com.payment.domain.bill.BillType;
import com.payment.repository.InMemoryBillRepository;
import com.payment.repository.InMemoryPaymentRepository;
import com.payment.service.BillService;
import com.payment.service.PaymentService;

/**
 * CommandDispatcherTest
 */
class CommandDispatcherTest {

    private CommandDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        Account account = new Account();
        InMemoryBillRepository billRepo = new InMemoryBillRepository();
        InMemoryPaymentRepository paymentRepo = new InMemoryPaymentRepository();
        BillService billService = new BillService(billRepo);
        Clock clock = Clock.fixed(Instant.parse("2020-10-25T00:00:00Z"), ZoneId.of("UTC"));
        PaymentService paymentService = new PaymentService(account, billRepo, paymentRepo, clock);

        billService.createBill(BillType.ELECTRIC, 200_000L, LocalDate.of(2020, 10, 25), "EVN HCMC");
        billService.createBill(BillType.WATER, 175_000L, LocalDate.of(2020, 10, 30), "SAVACO HCMC");
        billService.createBill(BillType.INTERNET, 800_000L, LocalDate.of(2020, 11, 30), "VNPT");

        dispatcher = new CommandDispatcher(account, billService, paymentService);
    }

    @Test
    void executesCoreExampleFlowEndToEnd() {
        assertEquals("Your available balance: 1000000", dispatcher.dispatch("CASH_IN 1000000"));
        assertTrue(dispatcher.dispatch("LIST_BILL").contains("EVN HCMC"));

        String payOne = dispatcher.dispatch("PAY 1");
        assertTrue(payOne.contains("Payment has been completed for Bill with id 1."));
        assertTrue(payOne.contains("Your current balance is: 800000"));

        assertEquals("Sorry! Not found a bill with such id", dispatcher.dispatch("PAY 10"));
        assertEquals("Sorry! Not enough fund to proceed with payment.", dispatcher.dispatch("PAY 2 3"));

        String dueDate = dispatcher.dispatch("DUE_DATE");
        assertTrue(dueDate.contains("SAVACO HCMC") && dueDate.contains("VNPT"));

        assertTrue(dispatcher.dispatch("LIST_PAYMENT").contains("PROCESSED"));
        assertTrue(dispatcher.dispatch("SEARCH_BILL_BY_PROVIDER VNPT").contains("INTERNET"));
        assertEquals("Good bye!", dispatcher.dispatch("EXIT"));
        assertTrue(dispatcher.isExitCommand("EXIT"));
    }
}