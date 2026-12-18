# Bill Payment Service

A command-line bill payment application written in plain Java 21 (no external libraries except JUnit 5 for testing).

## Requirements
- Java 21+
- Maven 3.9+
- Linux / macOS

## Build & Run
```bash
cd bill-payment
mvn clean package
java -jar target/bill-payment-1.0-SNAPSHOT.jar
```

Run tests only:
```bash
cd bill-payment
mvn clean test
```

## Supported Commands
- `CASH_IN <amount>` — Add funds to the customer account
- `LIST_BILL` — List all bills
- `PAY <billId> [billId2 ...]` — Pay one or multiple bills (prioritized by earliest due date)
- `DUE_DATE` — List unpaid bills sorted by due date ascending
- `LIST_PAYMENT` — List payment transaction history
- `SEARCH_BILL_BY_PROVIDER <provider>` — Search bills by provider (case-insensitive)
- `EXIT` — Exit the interactive shell

## Design & Architecture
- **Package-by-Aggregate DDD structure** under `com.payment`:
  - `domain.common`: shared `PaymentException` hierarchy and `InvalidAmountException`
  - `domain.account`: `Account` entity with positive-amount, overflow, and sufficient-fund invariants
  - `domain.bill`: `Bill`, `BillType`, `BillState`, and bill domain exceptions
  - `domain.payment`: `Payment`, `PaymentState`
  - `repository`: `BillRepository`, `PaymentRepository` interfaces + in-memory implementations
  - `service`: `BillService` (full CRUD + due-date/provider queries) and `PaymentService` (injected `java.time.Clock` for deterministic testing)
  - `cli`: functional `Command` interface, `CommandDispatcher`, and `TableFormatter`

## Assumptions
1. **Single customer & in-memory storage:** The application manages a single customer account with in-memory repositories; data resets on restart.
2. **Initial seed data:** On startup, the 3 sample bills from the specification (`ELECTRIC`, `WATER`, `INTERNET`) are pre-loaded so `LIST_BILL` and `PAY` work immediately.
3. **Currency representation:** Amounts are positive whole numbers represented as `long` (VND), with overflow protection on `CASH_IN`.
4. **Atomic multi-bill payment (`PAY <id1> <id2> ...`):** Paying multiple bills is all-or-nothing—if any bill is missing, already paid, or total funds are insufficient, no bill is charged. When funds are sufficient, bills are processed in ascending order of `dueDate` (tie-broken by `id`).
5. **Paid bill immutability:** Once a bill is `PAID`, it cannot be paid again, updated, or deleted.
6. **Supported bill types:** Restricted to `BillType` (`ELECTRIC`, `WATER`, `INTERNET`) for type safety.
7. **Scope within 2-hour timebox:** Bill CRUD (`create`, `update`, `delete`, `get`) is implemented and unit-tested in `BillService`; scheduled auto-payments (`SCHEDULE`) are left for future work (foundation already prepared via `PaymentState.PENDING` and injected `Clock`).