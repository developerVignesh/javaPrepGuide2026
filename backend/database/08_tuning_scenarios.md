[⬅️ Back to Index](../../README.md)

# Set 9: Database (SQL, Design, Performance)
## Batch 91: Real-world DB Tuning Scenarios (Questions 86-100)

---

## 86. A query that worked fine before is suddenly slow â€” how do you debug it?

### 1. ðŸ” Root Cause & Diagnostic Path
1. **Explain Plan**: Did the optimizer change the plan (e.g., from Index Seek to Full Scan)?
2. **Data Volume**: Did the table grow past a "threshold" where a scan is now lethal?
3. **Stale Stats**: Does the DB think the table still has 100 rows when it has 1M?
4. **Locking**: Is the query waiting for a background maintenance job (Vacuum/Index Rebuild)?

### 2. ðŸ—ï¸ Solution
- **Action**: Run `ANALYZE` (Postgres) or `UPDATE STATISTICS` to refresh the optimizer's knowledge.
- **Action**: Force the index if necessary (though rare in modern DBs).

---

## 87. Production DB CPU is very high â€” what would you check first?

### 1. ðŸ—ï¸ Debugging Flow (HLD)
```mermaid
graph TD
    HighCPU[DB CPU > 90%] --> PG_STAT[Check ACTIVE Sessions]
    PG_STAT -->|Many Blocked| Locks[Check for Long-Running Transactions]
    PG_STAT -->|Many Active| Queries[Check for Sequential Scans]
    Queries -->|Explain| MissingIndex[Missing Index / Wrong Plan]
    Queries -->|Sorts| TempTable[High Sorting: Increase work_mem]
```

### 2. ðŸ” Diagnostic Queries
- **Postgres**: `SELECT query, state, age(now(), query_start) FROM pg_stat_activity WHERE state != 'idle' ORDER BY age DESC;`

---

## 90. DB connections are getting exhausted â€” what are the likely reasons?

### 1. ðŸ—ï¸ Senior Reasoning
1. **Application Connection Leak**: Try/Finally blocks missing around JDBC/Hibernate sessions.
2. **Slow Transactions**: Transactions that stay idle after a query (e.g., calling an External API *inside* a DB transaction).
3. **Traffic Spike**: More requests than the pool can handle.
4. **Pool Configuration**: `maximumPoolSize` set too low.

### 2. ðŸ—ï¸ Solution
- **The "External API" Rule**: Never call a 3rd party API inside a database `@Transactional` block. This keeps the connection "Held" but "Idle" for the duration of the network call.

---

## 92. How do you optimize batch inserts and batch updates?

### 1. ðŸ—ï¸ SQL Strategy
- **Disable Constraints**: (Carefully) Disable Foreign key checks during the load.
- **Multi-row Insert**: `INSERT INTO tbl (id, name) VALUES (1, 'a'), (2, 'b'), (3, 'c')...` (much faster than 1,000 separate calls).
- **Copy Command**: In Postgres, use **COPY** instead of `INSERT`. It bypasses the SQL parser for raw data loading.

---

## 94. How do you optimize reporting queries without hurting OLTP traffic?

### 1. ðŸ—ï¸ High-Level Design (HLD)
- **Read Replica**: Send all "Select Count/Sum/Avg" queries to a dedicated **Replica (Follower)** database instance.
- **Reporting Database**: Use a separate DB like **Clickhouse** or **BigQuery** for analytical queries (OLAP).
- **Materialized Views**: Pre-calculate the reports once an hour and store the result in a regular table.

---

## 96. How do you tune DB access in a Spring Boot / JPA application?

### 1. ðŸ—ï¸ Senior Checklist
1. **Lazy Loading**: Ensure all associations are `FetchType.LAZY` by default.
2. **DTO Projections**: `SELECT new UserDTO(u.name) FROM User u` instead of fetching the whole entity.
3. **Fetch Joins**: Use `JOIN FETCH` to solve the N+1 problem in a single query.
4. **Batch Size**: Set `hibernate.jdbc.batch_size = 50`.

---

## 98. How do you identify N+1 query problems in real applications?

### 1. ðŸ” Tooling
- **Hibernate Statistics**: Enable `spring.jpa.properties.hibernate.generate_statistics=true`.
- **Console Monitoring**: Use `spring.jpa.show-sql=true` in Local Dev.
- **Visual Profiler**: Use **p6spy** or **glowroot** to see the "Waterfall" of 100 queries triggered by a single API call.

---

## 100. If a system needs to handle 10x DB traffic, what would you optimize first?

### 1. ðŸ—ï¸ The Multi-Stage Playbook
1. **Phase 1: Cache (Redis)**: Offload 90% of reads from the DB.
2. **Phase 2: Partitioning**: Shard the high-traffic tables (e.g., Users 1-1M on Node A, 1M-2M on Node B).
3. **Phase 3: CQRS**: Completely separate the Command (Write) and Query (Read) models.
4. **Phase 4: Vertical Scale**: Move to high-memory instances to keep most of the "Working Set" indices in the **RAM Buffer Cache.**

### ðŸ’¡ Final Quote
"A good database engineer doesn't build the fastest query; they build a system that can absorb errors and scale without a total teardown."
---

**Finalizing Master Index.**

---
[⬅️ Back to Index](../../README.md)
