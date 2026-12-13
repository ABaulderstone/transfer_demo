# transfer_demo

A deliberately simple model of a financial domain (clients, accounts, transfers, fees, audit, notifications and statements) for showing the common ways Spring's `@Transactional` goes wrong.

This repository accompanies the blog post **[TODO: post title](TODO: link)**.

The domain is kept small so that the transaction behaviour is the only interesting part. Money moving between accounts gives clear stakes: if a transfer half-completes, money appears or disappears, and the integration tests can show it happening.

## How to read this repo

**The git history is the tutorial.** Each pitfall is added as a *broken* commit (often with a failing test that exposes it), and the next commit fixes it. To see a problem for yourself, check out the broken commit and run the tests, then check out the fix and run them again.

```bash
git log --oneline --reverse
git checkout 49a6c50   # e.g. the transfer service with no transaction
./mvnw test
git checkout main
```

`main` holds the fixed version of everything. Comments in the code explain why each fix works.

## The pitfalls

| # | Pitfall | Broken | Fixed | Test |
|---|---------|--------|-------|------|
| 1 | **No transaction at all.** The debit commits and the credit fails, so money disappears. | `49a6c50`, `5dab8a1` | `2caf202` | `TransferAtomicityTest` |
| 2 | **Self-invocation.** `this.transfer()` skips the Spring proxy, so `@Transactional` is silently ignored. | `a0e06cc`, `6452c9d` | `b176064` (move the method to a separate bean) | `BatchTransferTest` |
| 3 | **Checked exceptions commit by default.** Spring only rolls back on unchecked exceptions unless you tell it otherwise. | `b04427f` | `97c8c97` (`rollbackFor`) | `InsufficientFundsTest` |
| 4 | **Catching the exception swallows the rollback.** If the exception never leaves the proxy, the transaction commits. | `59de8c2` | `307f805` (reverted on purpose) | `TransferAtomicityTest` |
| 5 | **Audit log joins the caller's transaction.** The failure record rolls back along with the failed transfer. | `f0868c0` | `0b2c711` (`Propagation.REQUIRES_NEW`) | `AuditTest` |
| 6 | **`REQUIRES_NEW` needs a second connection.** With a small enough pool it starves and hides the original error. | — | `d67349c` (shows the failure) | `AuditPoolOfOneTest` |
| 7 | **`@Transactional` on an object that isn't a bean.** `new FeeRun(...)` has no proxy, so the annotation does nothing. | `4def032` | `02da906` (put the transaction on the `FeeService` bean) | `FeeRunTest` |
| 8 | **Side effects inside the transaction.** The email goes out even when the transfer later rolls back. | `a33cc66` | `1961fa2` (`@TransactionalEventListener(AFTER_COMMIT)`) | `NotificationTest` |
| 9 | **`@Async` called from inside a transaction.** The background thread runs before the commit and outside the persistence context (`LazyInitializationException`). | `9ba8b13` | `d00232e` (publish an event and handle it after commit in a `REQUIRES_NEW` transaction) | `StatementTest` |

### Seeing transactions at runtime

`TxProbe.log(...)` (in `common/TxProbe.java`) is called at the key points. It logs whether a transaction is active, its name and the current thread:

```
[tx-probe] TransferService.transfer -> active=true, name=...TransferService.transfer, thread=http-nio-8080-exec-1
```

Watch these lines in the test or application output to see where transactions start, get joined, get suspended or are missing.

## Running it

### Prerequisites

- Java 21
- Docker (Postgres runs in a container, both for the app and for the tests)

You don't need to install Maven. Use the included `./mvnw` wrapper.

### Run the tests

```bash
./mvnw test
```

The integration tests use [Testcontainers](https://testcontainers.com/) to start a throwaway `postgres:17-alpine` container. This is the main way to explore the project: each pitfall has a test.

### Run the application

```bash
./mvnw spring-boot:run
```

`spring-boot-docker-compose` reads `compose.yaml` and starts Postgres for you. Flyway applies the schema from `src/main/resources/db/migration`. The API listens on `http://localhost:8080`.

You can also run the app against a Testcontainers-managed Postgres instead of Docker Compose:

```bash
./mvnw spring-boot:test-run
```

### Try the API

```bash
# Create a client and two accounts
curl -s -X POST localhost:8080/api/clients \
  -H 'Content-Type: application/json' \
  -d '{"name":"Joe Citizen","email":"joe@example.com"}'

curl -s -X POST localhost:8080/api/clients/1/accounts \
  -H 'Content-Type: application/json' -d '{"openingBalance":"100.00"}'
curl -s -X POST localhost:8080/api/clients/1/accounts \
  -H 'Content-Type: application/json' -d '{"openingBalance":"0.00"}'

# Transfer money
curl -s -X POST localhost:8080/api/transfers \
  -H 'Content-Type: application/json' \
  -d '{"fromAccountId":1,"toAccountId":2,"amount":"30.00"}'

# Freeze the destination and try again. The transfer fails and rolls back,
# and a FAILED audit entry survives.
curl -s -X POST localhost:8080/api/accounts/2/freeze
curl -s -X POST localhost:8080/api/transfers \
  -H 'Content-Type: application/json' \
  -d '{"fromAccountId":1,"toAccountId":2,"amount":"30.00"}'
curl -s 'localhost:8080/api/audit?accountId=1'
```

### Endpoints

| Method | Path | Purpose |
|--------|------|---------|
| `POST` | `/api/clients` | Create a client |
| `GET` | `/api/clients/{id}` | Get a client |
| `POST` | `/api/clients/{clientId}/accounts` | Open an account |
| `GET` | `/api/accounts/{id}` | Get an account |
| `POST` | `/api/accounts/{id}/freeze` / `unfreeze` | Freeze or unfreeze an account (credits to a frozen account fail) |
| `POST` | `/api/transfers` | Transfer between two accounts |
| `POST` | `/api/transfers/batch` | Run several transfers, each in its own transaction |
| `GET` | `/api/transfers/{id}` | Get a transfer |
| `POST` | `/api/clients/{clientId}/fee-run` | Charge a fee from every account a client holds, all or nothing |
| `GET` | `/api/audit?accountId=` | Audit trail for an account |
| `POST` | `/api/accounts/{accountId}/statements` | Request a statement (generated in the background) |
| `GET` | `/api/accounts/{accountId}/statements` | List statements |
| `GET` | `/actuator/health` | Health check |

Errors are returned as [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) Problem Details.

## Notes on configuration

- `spring.jpa.open-in-view=false`: lazy loading outside a service transaction fails loudly, so bugs show up instead of hiding behind the open session.
- `spring.jpa.hibernate.ddl-auto=validate`: Flyway owns the schema, and Hibernate only checks that the schema matches the entities.
- Email is faked (`FakeEmailSender`), so the tests can check what would have been sent.

## Stack

Spring Boot 4.2, Java 21, Spring Data JPA, Flyway, PostgreSQL 17, Testcontainers.
