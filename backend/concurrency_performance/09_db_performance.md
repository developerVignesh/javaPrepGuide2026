[⬅️ Back to Index](../../README.md)

# Set 8: Concurrency & Performance
## Batch 81: DB & I/O Performance (Questions 76-85)

---

## 76. What is N+1 query problem?

### 1. ðŸ“Œ Definition & Concept
The N+1 problem occurs when an application fires one query to fetch a list of entities (the "1"), and then performs one additional query for each item (the "N") to fetch related data.

### 2. ðŸ—ï¸ Performance Diagram
```mermaid
sequenceDiagram
    participant App
    participant DB
    App->>DB: SELECT * FROM users (Get 100 users)
    DB-->>App: Results: [User1, User2... User100]
    Note over App,DB: Performance Killer Starts Here
    App->>DB: SELECT * FROM address WHERE user_id = 1
    App->>DB: SELECT * FROM address WHERE user_id = 2
    Note over App,DB: ... 98 more times ...
```

### 3. ðŸ”„ How to Fix
- **Eager Loading**: Use `JOIN FETCH` (Hibernate) or `INCLUDE` (Entity Framework).
- **Batch Fetching**: Use `@BatchSize(25)` so it fetches 25 addresses at a time using `WHERE user_id IN (...)`.
- **DTO Projection**: Fetch only the needed fields via a single custom SQL Join.

---

## 77. What is indexing and why important?

### 1. ðŸ“Œ Definition & Concept
An index is a B-Tree (or Hash) data structure that allows the database to find rows much faster than a sequential scan (Sequential Scan).

### 2. ðŸ—ï¸ Internal Structure
Imagining a Phone Book:
- **No Index**: You have to read every single page from A to Z to find "Zuckery." (O(N) time).
- **Index**: You jump to the "Z" section and then binary search. (O(log N) time).

### 3. âš–ï¸ The Cost
- **Writes are slower**: Every `INSERT`, `UPDATE`, and `DELETE` must also update the index.
- **Disk Usage**: Indices take up extra space on disk and memory.
- **Over-indexing**: If you have 20 indices on one table, writes will become painfully slow.

---

## 78. What is connection pool exhaustion?

### 1. ðŸ“Œ Definition & Concept
When all connections in the pool (e.g., 50 connections) are currently in use, and new incoming requests are blocked waiting for a connection to be returned.

### 2. ðŸ—ï¸ Failure Flow
```mermaid
graph TD
    App[Request 51] --> Wait[Wait for Connection...]
    Wait -->|30 seconds| Timeout[ConnectionTimeoutException]
    Timeout --> Error[500 Internal Server Error]
```

### 3. ðŸ” How to Debug
- **Leaked Connections**: Are you forgetting to close connections (or `Transaction` is never committing)?
- **Slow Queries**: If queries take 5 seconds, they keep the connection "occupied" longer, leading to faster exhaustion.
- **Incorrect Pool Size**: Is the pool too small for the peak traffic?

---

## 79. What is DB locking and contention?

### 1. ðŸ” Scenario & Requirements
Two threads trying to update the same row: `UPDATE inventory SET count = count - 1 WHERE id = 1`.

### 2. ðŸ—ï¸ Locking Diagram
```mermaid
graph LR
    T1[Thread 1] -->|Acquire Lock| R1[Row ID: 1]
    T2[Thread 2] -->|Blocked| R1
    Note over T2: Waits until T1 commits/rolls back
```

### 3. ðŸ”„ Contention Issues
If 100 threads try to update the same "Global Configuration" row, they will line up sequentially. The database might have high CPU usage just managing the "Lock Queue."
- **How to Fix**: Partition the data. Instead of 1 row for 100 items, have 10 rows with 10 items each.

---

## 80. What is transaction isolation level?

### 1. ðŸ—ï¸ Comparison Matrix
| Isolation Level | Dirty Read | Non-Repeatable Read | Phantom Read |
| :--- | :--- | :--- | :--- |
| **READ UNCOMMITTED** | Yes | Yes | Yes |
| **READ COMMITTED** | No | Yes | Yes |
| **REPEATABLE READ** | No | No | Yes |
| **SERIALIZABLE** | No | No | No |

### 2. ðŸ” Performance Impact
- **READ COMMITTED**: Highest performance (Standard for Postgres).
- **SERIALIZABLE**: Lowest performance. It uses full range-locking, which practically turns the DB into a single-threaded execution engine for that table.

---

## 81. High DB load â†’ what strategies?

### 1. ðŸ—ï¸ Performance Playbook
1. **Vertical Scaling**: Bigger RAM and NVMe SSDs.
2. **Horizontal Scaling (Read Replicas)**: Send all `SELECT` queries to a "Follower" instance and `INSERT/UPDATE` to the "Primary."
3. **Connection Pooling**: Use **PgBouncer** or **ProxySQL** to manage thousands of active application connections efficiently.
4. **Caching**: Move 80% of reads to Redis.

---

## 82. Slow query â†’ how to optimize?

### 1. ðŸ” Senior Checklist
1. **Analyze**: Use `EXPLAIN ANALYZE`. Look for "Seq Scan."
2. **Index**: Apply the missing index.
3. **Cardinality**: Is the index being used? If the column only has two values (True/False), the DB might ignore the index.
4. **Joins**: Are you joining too many tables? (Limit it to < 5).
5. **Data Locality**: Are you fetching columns you don't need (e.g., `text` blobs)?

---

## 83. Too many DB connections â†’ solution?

### 1. ðŸ” Scenario & Requirements
Your app scales to 50 nodes. Each node has a pool of 20 = 1,000 connections. Your DB starts lagging.

### 2. ðŸ—ï¸ HLD Fix
```mermaid
graph LR
    App[App Nodes 1...50] --> Proxy[PgBouncer / ProxySQL]
    Proxy -->|Multiplexed| DB[(Database Instance)]
```
- **External Pooler**: Don't let each app node maintain a dedicated persistent link. Use a middleware proxy that multiplexes many users onto a small, constant set of DB links.

---

## 84. Concurrent updates â†’ how to handle?

### 1. ðŸ—ï¸ Comparison Matrix
- **Pessimistic**: `SELECT ... FOR UPDATE`. Safe, but holds the connection longer.
- **Optimistic**: `@Version` column. Fast, but crashes if there's high conflict.
- **Conflict-free (CRDT)**: `UPDATE ... SET count = count + 1`. Best for simple counters where you don't need a current-state check.

---

## 85. Large dataset processing â†’ batching vs streaming?

### 1. ðŸ—ï¸ Feature Comparison
- **Batching**: Read 1000 rows -> Process -> Store -> Clear Memory. Good for keeping memory footprint constant.
- **Streaming**: Read 1 row at a time via a Database **Cursor**. Good for processing 10GB of data on a 512MB RAM machine.

### 2. ðŸ”„ Implementation (Java)
- Use `Stream<Entity> resultStream = repository.streamAll()`. 
- **Crucial**: Use `scroll()` or `ScrollableResults` in JPA to avoid the "Memory Explosion" of loading the whole collection into the JVM heap.

---
[⬅️ Back to Index](../../README.md)
