# Splitwise — Spring Boot backend

A low-level design and implementation of group expense sharing, with an emphasis on financial consistency, concurrent requests and simple database access patterns.

Portfolio project · Khustar Ansari

## 1. Functional requirements

- Register users and authenticate API requests.
- Create, list, view, update and soft-delete groups.
- Automatically make the group creator an admin; allow admins to add/remove members and promote another admin.
- Allow members to leave only when every pairwise obligation is zero. The last admin must promote another member before leaving.
- Add, retrieve, paginate, edit and soft-delete expenses. Support multiple payers and arbitrary participating group members.
- Support EQUAL, EXACT and PERCENTAGE splits.
- Display pairwise debts, total owed, total receivable and net balance for each member, including settled members.
- Record partial or full settlements; reject self-settlements, overpayment and unauthorized senders.
- Preserve expense versions via audit snapshots and provide settlement history.
- Provide optional simplified debt suggestions without silently rewriting actual pairwise obligations.

Scope: INR only (paise); settlements are records of external payments, not bank transfers. No UI, FX, invitations, notifications or real payment gateway. HTTP Basic is used for an API-only local demo, not public deployment.

## 2. Non-functional requirements

| Requirement | Design |
|---|---|
| Correctness | Integer minor units; sum of shares and payments equals total; all pairwise contributions sum to zero across users. |
| Atomicity | One PostgreSQL transaction for an expense, splits, contributions, balances and idempotency receipt. |
| Concurrency | Group row lock before any mutation; atomic UPSERT; expense version check prevents stale overwrite. |
| Retry safety | Idempotency key scoped to actor, group and operation, with request hash. |
| Read consistency | Repeatable-read snapshots for multi-query read APIs. |
| Performance | Indexed group-scoped queries, batch inserts and keyset pagination for expense and settlement history. |
| Security | BCrypt, authentication, member/admin checks; use TLS and production token auth before public deployment. |
| Observability | Actuator health, standard application logging; production metrics and tracing are extensions. |
| Availability | Stateless application replicas sharing PostgreSQL; production requires database HA, backups and recovery drills. |

These are design goals, not measured latency or availability claims.

## 3. API design

All endpoints use prefix /api/v1. All except user registration require HTTP Basic authentication. Financial mutations and group creation require Idempotency-Key.

| Method | Path | Purpose |
|---|---|---|
| POST | /users | Register name, email, password |
| POST | /groups | Create group |
| GET | /groups | List my active groups |
| GET | /groups/{g} | Group details and active members |
| PUT | /groups/{g} | Update name and description (admin) |
| DELETE | /groups/{g} | Archive settled group (admin) |
| POST | /groups/{g}/members | Add existing userId (admin) |
| DELETE | /groups/{g}/members/{u} | Leave/remove member |
| PUT | /groups/{g}/members/{u}/admin | Promote member |
| POST | /groups/{g}/expenses | Create expense |
| GET | /groups/{g}/expenses?before=...&limit=20 | Expense list, including deleted records |
| GET | /groups/{g}/expenses/{e} | Expense, payers, splits and contributions |
| PUT | /groups/{g}/expenses/{e}?version=1 | Replace expense (creator/admin) |
| DELETE | /groups/{g}/expenses/{e}?version=1 | Reverse expense (creator/admin) |
| GET | /groups/{g}/expenses/{e}/history | Audit snapshots |
| GET | /groups/{g}/balances | Group and personal balances |
| POST | /groups/{g}/settlements | Record payment by authenticated sender |
| GET | /groups/{g}/settlements?before=...&limit=20 | Settlement history |

Creation returns 201 and an ID; update expense returns 200 and ID; other mutations return 204 where appropriate. Validation 400, authentication 401, authorization 403, missing resource 404, business conflict 409. Lock acquisition/timeout may return 503. For pagination pass the last returned id as the next before value.

## 4. Database schema

See [Flyway migration](src/main/resources/db/migration/V1__schema.sql) for all constraints and indexes.

```mermaid
erDiagram
    USERS ||--o{ GROUP_MEMBERS : joins
    GROUPS ||--o{ GROUP_MEMBERS : contains
    GROUPS ||--o{ EXPENSES : records
    EXPENSES ||--o{ EXPENSE_PAYERS : funded_by
    EXPENSES ||--o{ EXPENSE_SPLITS : shared_by
    EXPENSES ||--o{ EXPENSE_DEBT_CONTRIBUTIONS : generates
    EXPENSES ||--o{ EXPENSE_EVENTS : audited_by
    GROUPS ||--o{ PAIRWISE_BALANCES : aggregates
    GROUPS ||--o{ SETTLEMENTS : records
    USERS ||--o{ IDEMPOTENCY_REQUESTS : retries
```

| Table | Primary key | Reason |
|---|---|---|
| users | id | Identity and password hash |
| groups | id | Group metadata and lifecycle |
| group_members | group_id, user_id | Many-to-many relationship and role |
| expenses | id | Original/current expense facts and version |
| expense_payers | expense_id, user_id | Who paid how much |
| expense_splits | expense_id, user_id | Who consumed how much |
| expense_debt_contributions | expense_id, user_id_1, user_id_2 | Exact current expense impact, reversible |
| expense_events | id | Immutable application-level audit snapshots |
| pairwise_balances | group_id, user_id_1, user_id_2 | Fast current debt lookup |
| settlements | id | Actual recorded payment history |
| idempotency_requests | actor_id, scope_id, operation, request_key | Retry receipt |

Always store the smaller user ID first in a pair. Positive balance means user1 should receive; negative means user1 owes. No reverse duplicate rows. Group net balances are derived, not stored separately.

## 5. Implementation and walkthrough

```mermaid
flowchart TD
    A[Expense request] --> B[Authenticate and lock group]
    B --> C[Check idempotency receipt]
    C --> D[Select split strategy]
    D --> E[Paid minus share map]
    E --> F[Match debtors and creditors]
    F --> G[Canonical signed deltas]
    G --> H[Insert expense, payers, splits and contributions]
    H --> I[Atomic pairwise UPSERT]
    I --> J[Audit snapshot and retry receipt]
    J --> K[Commit]
```

Code map:
- [Models](src/main/java/com/khustar/splitwise/Models.java): request/response records and canonical pair conversion.
- [SplitCalculator](src/main/java/com/khustar/splitwise/SplitCalculator.java): strategy registry, validations and rounding.
- [DebtCalculator](src/main/java/com/khustar/splitwise/DebtCalculator.java): sorted net map and two-pointer matching.
- [LedgerRepository](src/main/java/com/khustar/splitwise/LedgerRepository.java): JDBC, batch inserts, row locks, UPSERT and reversal.
- [ExpenseService](src/main/java/com/khustar/splitwise/ExpenseService.java): transactional expense lifecycle.
- [GroupService](src/main/java/com/khustar/splitwise/GroupService.java): membership and group lifecycle.
- [BalanceService](src/main/java/com/khustar/splitwise/BalanceService.java): reads, suggestions and settlements.
- [Idempotency](src/main/java/com/khustar/splitwise/Idempotency.java): request hashing and durable receipts.
- [ApiController](src/main/java/com/khustar/splitwise/ApiController.java): REST endpoints.

### Worked example

A pays ₹900 for A, B and C. API uses 90000 paise.

| User | Paid | Share | Net |
|---|---:|---:|---:|
| A (1) | 90000 | 30000 | +60000 |
| B (2) | 0 | 30000 | -30000 |
| C (3) | 0 | 30000 | -30000 |

Debtors B and C are matched against creditor A. Generated debts: (2,1,30000) and (3,1,30000). Canonical deltas: (1,2,+30000), (1,3,+30000).

If B later pays ₹600 for everyone, the new deltas are (1,2,-20000) and (2,3,+20000).

```sql
INSERT INTO pairwise_balances(group_id,user_id_1,user_id_2,balance)
VALUES (101,1,2,-20000)
ON CONFLICT(group_id,user_id_1,user_id_2)
DO UPDATE SET balance=pairwise_balances.balance+EXCLUDED.balance;
```

EXCLUDED is the incoming row. Existing +30000 plus incoming -20000 becomes +10000. No application-side read/modify/write race.

Final rows: (1,2,+10000), (1,3,+30000), (2,3,+20000). Group net: A +40000, B +10000, C -50000. B still owes A 10000 and receives 20000 from C.

For multiple payers, allocation uses ascending user ID after netting each user's share inside the expense. This is a chosen policy, not proportional payer reimbursement.

## 6. Edge cases and concurrency

| Case | Handling |
|---|---|
| ₹100 / 3 | 3334,3333,3333 paise, ascending user ID |
| Percentage rounding | Largest remainder, ties by user ID |
| JSON fractional minor units | Reject float-to-integer coercion |
| Invalid totals or duplicates | Reject before financial writes |
| Payer is also participant | Paid minus share |
| Payer outside group | Reject |
| Same request twice | Same receipt/resource ID; no second balance update |
| Same key, different body | 409 |
| Concurrent expenses | Group lock plus atomic UPSERT |
| Concurrent settlements | Lock group, then check outstanding debt |
| Concurrent expense edits | Version mismatch gives 409 |
| Expense edit/delete after settlement | Reverse original contribution; actual settlement remains |
| Former member debt reopened by edit | Reject and roll back until member re-added |
| Last admin leaves | Promote another first |
| Net zero but nonzero pairwise debts | Cannot leave or archive |
| Overflow | Checked arithmetic and PostgreSQL BIGINT range |
| Failure halfway through | Transaction rolls back all changes including receipt |

## 7. Run locally

Requires Java 21, Maven 3.9+, Docker with Compose.

```bash
docker compose up -d
mvn spring-boot:run
```

Check http://localhost:8080/actuator/health. Defaults are local development credentials only. Configure DB_URL, DB_USER and DB_PASSWORD for another database.

Register three users (fresh database IDs are generally 1, 2, 3; always use the returned IDs):

```bash
for name in a b c; do
  curl -s -X POST localhost:8080/api/v1/users \
    -H 'Content-Type: application/json' \
    -d "{\"name\":\"$name\",\"email\":\"$name@example.com\",\"password\":\"localpass123\"}"
  echo
done
curl -u a@example.com:localpass123 -X POST localhost:8080/api/v1/groups \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: goa-1' \
  -d '{"name":"Goa Trip","description":"Friends vacation"}'
```

Assuming the returned group ID is 1:

```bash
for id in 2 3; do
  curl -u a@example.com:localpass123 -X POST localhost:8080/api/v1/groups/1/members \
    -H 'Content-Type: application/json' -d "{\"userId\":$id}"
done
curl -u a@example.com:localpass123 -X POST localhost:8080/api/v1/groups/1/expenses \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: dinner-1' \
  -d '{"amount":90000,"splitType":"EQUAL","description":"Dinner","payers":[{"userId":1,"amount":90000}],"participants":[{"userId":1},{"userId":2},{"userId":3}]}'
curl -u b@example.com:localpass123 localhost:8080/api/v1/groups/1/balances
curl -u b@example.com:localpass123 -X POST localhost:8080/api/v1/groups/1/settlements \
  -H 'Content-Type: application/json' -H 'Idempotency-Key: payment-1' \
  -d '{"fromUserId":2,"toUserId":1,"amount":10000}'
```

EXACT participants: [{"userId":1,"amount":40000},{"userId":2,"amount":50000}].
PERCENTAGE participants: [{"userId":1,"percentageBps":4000},{"userId":2,"percentageBps":6000}].
Both examples assume total 90000 paise. Percentage basis points are integers; 4000 means 40%.

## 8. Tests

```bash
mvn -Dtest=CalculationTest test
mvn test
```

The second command needs a working Docker daemon for PostgreSQL Testcontainers. Tests cover the original example, multiple payers, rounding, invalid requests, randomized debt invariants, concurrent requests, duplicate idempotency keys, stale versions and reversal after settlement. Execution has not yet been verified in a Maven/Docker environment.

## 9. Interview preparation

See [SDE-2 interview questions and answers](docs/INTERVIEW.md) for design decisions, failure cases, scaling and trade-offs.

## 10. Known limitations

This is a backend learning/portfolio project. No real payments, production OAuth/JWT, rate limiter, distributed tracing, backup automation, email verification or notification outbox. Basic auth should not be exposed publicly as-is. Idempotency receipts are retained indefinitely and replay is subject to current group membership/status; a production retention and replay policy should be explicit. Group metadata updates are last-write-wins; expense updates have version checks. Simplified suggestions are informational; settlement API accepts only actual pairwise debts. History snapshots are JSON text in the API. Large groups serialize writes; this is a deliberate correctness-first trade-off.
