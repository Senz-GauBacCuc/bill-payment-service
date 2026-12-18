package com.payment.cli;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.payment.domain.account.Account;
import com.payment.domain.account.InsufficientFundException;
import com.payment.domain.bill.BillNotFoundException;
import com.payment.domain.common.PaymentException;
import com.payment.domain.payment.Payment;
import com.payment.service.BillService;
import com.payment.service.PaymentService;

/**
 * CommandDispatcher
 */
public class CommandDispatcher {

    private final Account account;
    private final BillService billService;
    private final PaymentService paymentService;
    private final Map<String, Command> commands = new HashMap<>();

    public CommandDispatcher(Account account, BillService billService, PaymentService paymentService) {
        this.account = account;
        this.billService = billService;
        this.paymentService = paymentService;
        registerCommands();
    }

    private void registerCommands() {
        commands.put("CASH_IN", this::handleCashIn);
        commands.put("LIST_BILL", args -> TableFormatter.formatBills(billService.listBills()));
        commands.put("PAY", this::handlePay);
        commands.put("DUE_DATE", args -> TableFormatter.formatBills(billService.listUnpaidBillsByDueDate()));
        commands.put("LIST_PAYMENT", args -> TableFormatter.formatPayments(paymentService.listPayments()));
        commands.put("SEARCH_BILL_BY_PROVIDER", this::handleSearchByProvider);
        commands.put("EXIT", args -> "Good bye!");
    }

    public boolean isExitCommand(String rawLine) {
        return rawLine != null && rawLine.trim().equalsIgnoreCase("EXIT");
    }

    private String handleCashIn(List<String> args) {
        if (args.size() != 1) {
            throw new IllegalArgumentException("Usage: CASH_IN <amount>");
        }
        account.cashIn(Long.parseLong(args.get(0)));
        return "Your available balance: " + account.getBalance();
    }

    private String handlePay(List<String> args) {
        if (args.isEmpty()) {
            throw new IllegalArgumentException("Usage: PAY <billId> [billId2 ...]");
        }
        List<Integer> billIds = args.stream().map(Integer::parseInt).toList();
        List<Payment> payments = paymentService.payBills(billIds);

        StringBuilder sb = new StringBuilder();
        for (Payment payment : payments) {
            sb.append("Payment has been completed for Bill with id ")
                    .append(payment.getBillId())
                    .append(".")
                    .append(System.lineSeparator());
        }
        sb.append("Your current balance is: ").append(account.getBalance());
        return sb.toString();
    }

    public String dispatch(String rawLine) {
        if (rawLine == null || rawLine.isBlank()) {
            return "";
        }
        String[] tokens = rawLine.trim().split("\\s+");
        String commandName = tokens[0].toUpperCase();
        List<String> args = tokens.length > 1
                ? Arrays.asList(Arrays.copyOfRange(tokens, 1, tokens.length))
                : List.of();

        Command command = commands.get(commandName);
        if (command == null) {
            return "Unknown command: " + commandName;
        }

        try {
            return command.execute(args);
        } catch (BillNotFoundException e) {
            return "Sorry! Not found a bill with such id";
        } catch (InsufficientFundException e) {
            return "Sorry! Not enough fund to proceed with payment.";
        } catch (PaymentException | IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    private String handleSearchByProvider(List<String> args) {
        if (args.isEmpty()) {
            throw new IllegalArgumentException("Usage: SEARCH_BILL_BY_PROVIDER <provider>");
        }
        return TableFormatter.formatBills(billService.searchByProvider(String.join(" ", args)));
    }
}