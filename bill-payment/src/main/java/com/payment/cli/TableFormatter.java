package com.payment.cli;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.payment.domain.bill.Bill;
import com.payment.domain.payment.Payment;

/**
 * TableFormatter
 */
public final class TableFormatter {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private TableFormatter() {
    }

    public static String formatBills(List<Bill> bills) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-10s %-10s %-10s %-12s %-10s %s",
                "Bill No.", "Type", "Amount", "Due Date", "State", "PROVIDER"));
        for (Bill bill : bills) {
            sb.append(System.lineSeparator());
            sb.append(String.format("%-10s %-10s %-10d %-12s %-10s %s",
                    bill.getId() + ".",
                    bill.getType(),
                    bill.getAmount(),
                    bill.getDueDate().format(DATE_FORMATTER),
                    bill.getState(),
                    bill.getProvider()));
        }
        return sb.toString();
    }

    public static String formatPayments(List<Payment> payments) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-10s %-14s %-11s %s",
                "No.", "Amount", "Payment Date", "State", "Bill Id"));
        for (Payment payment : payments) {
            sb.append(System.lineSeparator());
            sb.append(String.format("%-6s %-10d %-14s %-11s %d",
                    payment.getId() + ".",
                    payment.getAmount(),
                    payment.getPaymentDate().format(DATE_FORMATTER),
                    payment.getState(),
                    payment.getBillId()));
        }
        return sb.toString();
    }
}