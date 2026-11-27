# SDE-2 interview questions — Splitwise

## Requirements and modelling

**1. How do you approach an LLD interview?**
Clarify scope, identify write/read access patterns, model relationships, define invariants, then implement the critical business flow. Discuss transaction boundaries before distributed systems.

**2. Why separate payers and participants?**
A payer supplies money; a participant consumes a share. A person can be both, either, or neither. Multiple payers cannot be represented by a single paid_by field.

**3. What are the invariants?**
Sum paid = expense total = sum of shares. For each expense net = paid - share. All net contributions sum to zero. Every pairwise delta adds credit to one user and subtracts the same amount from another. Only active members may create new expenses.

**4. Why store pairwise balances instead of just net balances?**
Net tells how much a user receives overall but loses the relationship to individual creditors and debtors. Pairwise balances preserve the chosen bilateral allocation.

**5. Why canonical ordering?**
A and B are the same pair regardless of direction. A composite primary key and user1 < user2 give one row; sign determines direction.

**6. Why a separate contribution table?**
To reverse exactly what one expense added, even after future expenses and settlements. Recomputing a past allocation using a changed algorithm is risky.

**7. Why not maintain a group balance table?**
It is derived from pairwise rows. Avoid extra consistency obligations until measured read load warrants a transactional materialized projection.

**8. How do you design indexes?**
Use API access patterns: group/id for paginated expenses; group/user1/user2 primary key for balances; group/user2 for reverse lookup. Validate with EXPLAIN ANALYZE under realistic data.

## Algorithms and money

**9. Why not double?**
Binary floating point cannot exactly represent many decimal fractions. Store integer paise; reject fractional paise input. Use BigDecimal for decimal conversion at the boundary if needed, with explicit rounding.

**10. How do you split ₹100 three ways?**
10000 / 3 = 3333 paise, remainder 1. Assign the extra paisa by ascending ID. Sum remains 10000.

**11. How do percentages work?**
Use basis points, total 10000. Compute exact integer quotient and remainder for each share. Distribute leftover paise to the largest fractional remainders, then user ID as tie breaker.

**12. What if a payer is a debtor?**
A paid 900, B paid 300, total 1200, three shares of 400. B still owes 100. Determine role from paid minus share, not whether a payer exists.

**13. Why Strategy Pattern?**
The expense orchestration is stable, but split calculation changes by type. A strategy registry selects the algorithm; extending it requires a new enum/strategy registration, not changing transaction orchestration.

**14. Complexity?**
For N distinct involved users, deterministic sorting and TreeMap operations take O(N log N), space O(N). Matching after sorting is O(N) with at most N-1 edges for N nonzero users. Group reads process existing nonzero pairwise rows, up to O(M²) for M group members.

**15. Is greedy simplification globally optimal?**
No. It produces a valid settlement plan with at most N-1 transfers but does not guarantee minimum transaction count. The implementation returns suggestions only.

## Transactions, failures and concurrency

**16. How do you prevent lost updates?**
Use INSERT ON CONFLICT DO UPDATE SET balance = existing.balance + EXCLUDED.balance. PostgreSQL coordinates concurrent modifications. A separate SELECT and absolute UPDATE could overwrite another request.

**17. Why group-level locking if UPSERT is atomic?**
UPSERT protects one balance row, not cross-row rules such as membership, reversals or settlement validation. All group writers lock the parent group row before checking mutable facts.

**18. What happens across multiple pods?**
The lock lives in PostgreSQL, not JVM memory. All instances using the same database observe the same lock protocol. synchronized only protects one JVM.

**19. Two concurrent payments of ₹80 when debt is ₹100?**
First transaction locks group, records ₹80 and commits. Second obtains lock, sees ₹20 remaining, rejects ₹80. No overpayment.

**20. Expense saved but balance update failed?**
The enclosing Spring @Transactional service rolls back expense, payers, splits, contribution, audit and receipt. Runtime exceptions propagate. Calls must go through the Spring proxy.

**21. Response lost after commit?**
Retry with the same idempotency key. Under the group lock, read the receipt; if request hash matches return original ID. Receipt commits with the business effect.

**22. UPSERT vs idempotency?**
UPSERT prevents duplicate canonical rows, not duplicate increments. An idempotency key prevents applying the same logical request twice.

**23. How do you handle two editors?**
Both serialize through group lock. Compare caller version to current expense version. First increments version; second gets 409 if stale. Same-key retry returns receipt before version check.

**24. How do you delete or edit expenses?**
Reverse old contribution deltas. For edit, replace breakdown and apply new deltas. For delete, mark deleted. Keep audit snapshots and external settlement history. One transaction throughout.

**25. What if user already paid before expense deletion?**
The payment is a historical fact. Removing the expense can create opposite debt, representing refund owed. If this would reopen debt for a former member, reject until they rejoin.

**26. Why repeatable read for reads?**
Multiple SELECTs in one read request see a consistent snapshot; a membership change or expense commit midway cannot create an internally mixed response.

**27. Are deadlocks impossible?**
No. Consistent lock order reduces risk. The normal financial write touches only one group. PostgreSQL may abort a transaction; clients can retry safely with the same key. Configure lock/statement timeouts in production.

**28. How do you reconcile pairwise projection?**
Under a group lock, rebuild from contributions for active expenses plus reversed settlement deltas. Compare with stored pair rows. Repair through an audited administrative operation; no repair endpoint is shipped.

## Scaling and production readiness

**29. Why PostgreSQL?**
Relational integrity, transaction support, row locking, unique constraints and atomic UPSERT fit financial data. Kafka or Redis is not necessary for correctness here.

**30. When would Kafka help?**
Asynchronous notifications, audit replication or analytics after commit. Use transactional outbox and idempotent consumers. Do not split the core financial write across separate asynchronous services without a clear consistency model.

**31. What if one group becomes a hotspot?**
Group locking serializes writes. Measure lock wait and throughput, then consider carefully ordered pair-level locks, membership versioning and batching. Cross-pair operations require all relevant locks in stable order.

**32. How would you scale reads?**
Use indexed keyset pagination, fetch only relevant pairs for personal balance, optionally maintain net projection. Read replicas may lag; route read-after-write financial views to primary or use a consistency token.

**33. Security trade-offs?**
Local demo uses BCrypt + HTTP Basic; production requires HTTPS, token-based authentication, rate limiting, secret management and stronger audit/authorization. Never trust a userId from the body as authenticated identity.

**34. What about real payments?**
Use a separate payment intent with provider idempotency, verified webhooks, state machine and reconciliation. Record settlement only after confirmation. This project only records external payment declarations.

**35. How would you monitor the service?**
Measure p50/p95/p99 request latency, connection pool saturation, group lock wait, transaction rollback/deadlock count, idempotency conflicts and invariant failures. Use trace IDs without logging credentials or financial payloads unnecessarily.

**36. How do you test the concurrency claims?**
Use real PostgreSQL, two independent threads and synchronized start, assert final financial state and exactly one successful settlement when overpayment would otherwise occur. In-memory databases do not reliably reproduce PostgreSQL locks.

**37. What should happen when a member leaves with net zero?**
Check each pair, not net. They might owe A 100 and receive 100 from B. Leaving is allowed only with no actual bilateral obligations.

**38. How would you support accepting a simplified debt plan?**
Treat simplification as an explicit, versioned ledger transformation with audit and group consent. Preserve original expense history and net balances, and design reversals around the transformation. Current suggestions do not modify the ledger.

**39. What limits do you impose on idempotency?**
A unique scoped key and body hash. Current implementation retains receipts indefinitely and authorizes the caller before replay. Production should define retention, response replay guarantees and behavior after group deletion.

**40. What is the biggest design trade-off?**
Group-level serialization sacrifices per-group throughput for clear correctness. Start with the simplest reliable model, test invariants and optimize only after measuring real bottlenecks.
