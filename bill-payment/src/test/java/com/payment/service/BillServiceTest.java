package com.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.payment.domain.bill.Bill;
import com.payment.domain.bill.BillNotFoundException;
import com.payment.domain.bill.BillType;
import com.payment.repository.InMemoryBillRepository;

class BillServiceTest {

    private BillService billService;

    @BeforeEach
    void setUp() {
        billService = new BillService(new InMemoryBillRepository());
    }

    @Test
    void createAndListBillsAssignsSequentialIds() {
        Bill first = billService.createBill(BillType.ELECTRIC, 200_000L, LocalDate.of(2020, 10, 25), "EVN HCMC");
        Bill second = billService.createBill(BillType.WATER, 175_000L, LocalDate.of(2020, 10, 30), "SAVACO HCMC");

        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertEquals(List.of(first, second), billService.listBills());
    }

    @Test
    void getUpdateAndDeleteBillWorkAndThrowWhenNotFound() {
        Bill created = billService.createBill(BillType.ELECTRIC, 200_000L, LocalDate.of(2020, 10, 25), "EVN HCMC");

        Bill updated = billService.updateBill(
                created.getId(), BillType.ELECTRIC, 250_000L, LocalDate.of(2020, 10, 28), "EVN HCMC");
        assertEquals(250_000L, updated.getAmount());
        assertEquals(250_000L, billService.getBill(created.getId()).getAmount());

        billService.deleteBill(created.getId());
        assertThrows(BillNotFoundException.class, () -> billService.getBill(created.getId()));
        assertThrows(BillNotFoundException.class, () -> billService.deleteBill(99));
    }

    @Test
    void listUnpaidBillsByDueDateFiltersPaidAndSortsAscending() {
        Bill late = billService.createBill(BillType.INTERNET, 800_000L, LocalDate.of(2020, 11, 30), "VNPT");
        Bill paid = billService.createBill(BillType.ELECTRIC, 200_000L, LocalDate.of(2020, 10, 25), "EVN HCMC");
        Bill early = billService.createBill(BillType.WATER, 175_000L, LocalDate.of(2020, 10, 30), "SAVACO HCMC");
        paid.markAsPaid();

        List<Bill> dueBills = billService.listUnpaidBillsByDueDate();
        assertEquals(List.of(early, late), dueBills);
    }

    @Test
    void searchByProviderIsCaseInsensitive() {
        Bill evn = billService.createBill(BillType.ELECTRIC, 200_000L, LocalDate.of(2020, 10, 25), "EVN HCMC");
        Bill vnpt = billService.createBill(BillType.INTERNET, 800_000L, LocalDate.of(2020, 11, 30), "VNPT");

        assertEquals(List.of(vnpt), billService.searchByProvider("vnpt"));
        assertEquals(List.of(evn), billService.searchByProvider("  evn hcmc  "));
        assertTrue(billService.searchByProvider("FPT").isEmpty());
        assertTrue(billService.searchByProvider("   ").isEmpty());
    }
}
