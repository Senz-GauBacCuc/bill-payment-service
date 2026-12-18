package com.payment;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.Clock;
import java.time.LocalDate;

import com.payment.cli.CommandDispatcher;
import com.payment.domain.account.Account;
import com.payment.domain.bill.BillType;
import com.payment.repository.InMemoryBillRepository;
import com.payment.repository.InMemoryPaymentRepository;
import com.payment.service.BillService;
import com.payment.service.PaymentService;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) throws IOException {
        Account account = new Account();
        InMemoryBillRepository billRepo = new InMemoryBillRepository();
        InMemoryPaymentRepository paymentRepo = new InMemoryPaymentRepository();

        BillService billService = new BillService(billRepo);
        PaymentService paymentService = new PaymentService(account, billRepo, paymentRepo, Clock.systemDefaultZone());
        seedInitialBills(billService);

        CommandDispatcher dispatcher = new CommandDispatcher(account, billService, paymentService);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String output = dispatcher.dispatch(line);
                if (!output.isEmpty()) {
                    System.out.println(output);
                }
                if (dispatcher.isExitCommand(line)) {
                    break;
                }
            }
        }
    }

    private static void seedInitialBills(BillService billService) {
        billService.createBill(BillType.ELECTRIC, 200_000L, LocalDate.of(2020, 10, 25), "EVN HCMC");
        billService.createBill(BillType.WATER, 175_000L, LocalDate.of(2020, 10, 30), "SAVACO HCMC");
        billService.createBill(BillType.INTERNET, 800_000L, LocalDate.of(2020, 11, 30), "VNPT");
    }
}
