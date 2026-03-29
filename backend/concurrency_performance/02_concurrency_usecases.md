[⬅️ Back to Index](../../README.md)

# Set 8: Concurrency & Performance
## Batch 74: Concurrency Use-cases (Questions 11-20)

---

## 11. Two threads updating account balance â†’ how do you prevent inconsistency?

### 1. ðŸ” Scenario & Requirements
Two distinct threads (representing two transactions/users) attempt to update the same bank account balance simultaneously.
**Goal**: Ensure that both updates are reflected and the final balance is correct (Atomicity).

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
sequenceDiagram
    participant T1 as Thread 1
    participant T2 as Thread 2
    participant DB as Account Database
    Note over T1,T2: Race Condition Window
    T1->>DB: READ Balance ($100)
    T2->>DB: READ Balance ($100)
    T1->>T1: Add $50 (Local: $150)
    T2->>T2: Add $30 (Local: $130)
    T1->>DB: WRITE $150
    T2->>DB: WRITE $130 (OVERWRITE!)
```

### 3. ðŸ”„ Implementation Details
- **Solution A (Pessimistic Locking)**: Use `SELECT ... FOR UPDATE` in SQL. T2 cannot read or write until T1 finishes the transaction.
- **Solution B (Optimistic Locking)**: Use a `version` column. 
    - `UPDATE account SET balance = 150, version = 2 WHERE id = 1 AND version = 1`.
    - If T2 tries the same, the rows affected will be 0 (because version is now 2). T2 must retry.
- **Solution C (Atomic Operations)**: `UPDATE account SET balance = balance + 50 WHERE id = 1`. (The DB engine handles the atomicity internally).

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Pessimistic**: Safe but slow; can lead to deadlocks if many accounts are targeted.
- **Optimistic**: Fast for low-contention; but "Retries" add complexity to the application code.

---

## 12. Multiple users booking the last seat â†’ how do you avoid double booking?

### 1. ðŸ” Scenario & Requirements
A movie theatre has 1 seat left. 50 users click "Book" at the exact same millisecond. 
**Goal**: Only one user gets the seat; others receive a "Sold Out" message.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph TD
    UserA[User A] --> API
    UserB[User B] --> API
    API --> Lock{Distributed Lock: Redis}
    Lock -->|A gets lock| Svc[Booking Service]
    Lock -->|B fails| Err[409 Conflict / Sold Out]
    Svc --> DB[(SQL: Mark Seat Booked)]
    Svc -->|Release| Lock
```

### 3. ðŸ”„ Implementation Details
- **Distributed Lock**: Use **Redis SETNX** (Set if Not Exists) with a 10-second TTL. 
- **Method**: 
    1. Try `SET seat_1_lock uuid NX EX 10`.
    2. If successful, check DB if seat is still available.
    3. Perform payment and update DB.
    4. Release lock (Delete the key).
- **Fall-back**: Use a **Unique constraint** in the DB on `(show_id, seat_id)`. Even if the lock fails, the second DB insert will fail with a `ConstraintViolationException`.

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: High Availability vs Consistency. For booking, we choose **Consistency**. 
- **Mistake**: Not handling the case where the server crashes while holding the lock (Always use TTL/Expiration).

---

## 13. Two services updating same DB record â†’ how do you handle concurrency?

### 1. ðŸ” Scenario & Requirements
`Order-Service` and `Shipping-Service` both want to update the `Order` record in a shared database.

### 2. ðŸ—ï¸ Design Flow (HLD)
```mermaid
graph LR
    SvcA[Order Svc] --> DB[(Shared Postgres)]
    SvcB[Shipping Svc] --> DB
    Note over DB: Use Database Level Isolation
```

### 3. ðŸ”„ Implementation Details
- **Isolation Levels**: Set the DB transaction isolation to **REPEATABLE READ** or **SERIALIZABLE**.
- **Versioning**: Each service must include the `version` stamp in the WHERE clause (Optimistic Locking).
- **Implementation (JPA)**: Use the `@Version` annotation on the entity. Spring Data will automatically handle the version check and throw an `OptimisticLockingFailureException` if a conflict occurs.

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Retries. When a service fails due to a version mismatch, should it retry automatically? (Only if the operation is idempotent).

---

## 14. Multiple threads writing logs â†’ how do you ensure ordering?

### 1. ðŸ” Scenario & Requirements
100 threads in a Java app call `logger.info()`.
**Goal**: Logs shouldn't look like `In[He]f[llo]o` (interleaved text) and should ideally be in chronological order.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph LR
    T1[Thread 1] --> Q[BlockingQueue]
    T2[Thread 2] --> Q
    T3[Thread 3] --> Q
    Q --> Worker[Async Log Worker]
    Worker --> File[Log File / Console]
```

### 3. ðŸ”„ Implementation Details
- **Async Logging (Logback/Log4j2)**: Don't write directly to the surface from the app thread. 
- **Internal**: Use a **Ring Buffer** (LMAX Disruptor) or a `BlockingQueue`. App threads "Produce" log events; a single background thread "Consumes" and writes to disk.
- **Ordering**: Since only one thread is writing to the file, the output is never interleaved. Time-stamps are applied at the moment of "Produce".

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: If the queue fills up, should the app block (Wait for logger) or drop logs (Lose data)?
- **Production Setting**: Use `discardingThreshold` to drop DEBUG logs when under heavy pressure.

---

## 15. Shared cache updated by multiple threads â†’ how do you ensure consistency?

### 1. ðŸ” Scenario & Requirements
A global `Map<String, String>` is used for caching API responses.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph TD
    App -->|Check| Map{ConcurrentHashMap}
    Map -- Miss --> DB[(Slower DB)]
    DB -->|Compute & Write| Map
```

### 3. ðŸ”„ Implementation Details
- **Cache Stampede**: If 100 threads find the cache empty at the same time, they all hit the DB.
- **Solution**: Use `computeIfAbsent()`.
```java
cache.computeIfAbsent(key, k -> {
    return fetchDataFromDatabase(k); // Only ONE thread does this for a specific key
});
```
- **Internal**: `ConcurrentHashMap` locks only the specific bucket (segment), allowing other keys to be accessed in parallel.

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Computation time. If the DB call inside `computeIfAbsent` is very slow, it blocks other threads wanting to access that same bucket.

---

## 16. Multiple threads reading/writing config â†’ how do you design safely?

### 1. ðŸ” Scenario & Requirements
A `Config` object is read millions of times per second but updated only once a day.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph LR
    Readers[1000s of Reader Threads] --> Lock{ReadWriteLock}
    Writer[1 Writer Thread] --> Lock
    Lock --> Data[Config Object]
```

### 3. ðŸ”„ Implementation Details
- **ReentrantReadWriteLock**: Allows multiple readers simultaneously, but the writer gets exclusive access.
- **Alternative (Copy-On-Write)**:
```java
// On Update:
volatile Config currentConfig = ...;
void updateConfig(NewDetails d) {
    currentConfig = new Config(d); // Atomic reference swap
}
```
`volatile` ensures that as soon as the reference is swapped, all readers see the new object immediately without needing a lock.

### 4. âš–ï¸ Trade-offs & Production Considerations
- **ReadWriteLock**: Slower for extremely high frequency reads due to lock bookkeeping overhead. 
- **Volatile Swap**: Best for "Read-Mostly" scenarios.

---

## 17. Inventory decrement in e-commerce â†’ how do you avoid overselling?

### 1. ðŸ” Scenario & Requirements
Flash sale: 1000 units, 100k users.
**Goal**: No matter how the app scales, exactly 1000 units are sold.

### 2. ðŸ—ï¸ Design Flow (HLD)
```mermaid
sequenceDiagram
    participant User
    participant API
    participant Redis
    participant DB
    User->>API: Buy Item
    API->>Redis: DECR inventory_count (Atomic)
    Note over Redis: Result = 999
    Redis-->>API: Success
    API->>DB: Record Transaction (Async)
```

### 3. ðŸ”„ Implementation Details
- **Atomic Counter**: Use **Redis DECR**. It returns the value AFTER decrementing.
- **Logic**: 
    1. `val = redis.decr(key)`
    2. If `val < 0`: `redis.incr(key)` (rollback) and return "Out of Stock".
    3. If `val >= 0`: Proceed to payment.
- **DB Level**: `UPDATE products SET stock = stock - 1 WHERE id = 1 AND stock > 0`. (Atomic at DB level).

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Redis can be out of sync with DB if a process crashes after Redis decr but before DB update. (Solution: Periodic reconciliation).

---

## 18. Multiple API calls updating same resource â†’ how do you make it safe?

### 1. ðŸ” Scenario & Requirements
Two distinct users (or two browser tabs) updating the same "User Profile" description.

### 2. ðŸ—ï¸ Design Flow (HLD)
```mermaid
graph LR
    Client1[Client 1: v1] -->|Update| Svc[Profile Svc]
    Client2[Client 2: v1] -->|Update| Svc
    Svc --> DB[(DB: version check)]
```

### 3. ðŸ”„ Implementation Details
- **ETag (Web Standards)**:
    1. Client GETs record -> Server returns Header `ETag: "v1"`.
    2. Client sends PUT -> Includes Header `If-Match: "v1"`.
    3. Server checks if current DB version is still "v1".
    4. If it changed to "v2", return `412 Precondition Failed`.

### 4. âš–ï¸ Trade-offs & Production Considerations
- **User Experience**: The user must be prompted: "The record has been updated by someone else. Do you want to overwrite or merge?"

---

## 19. Parallel file processing â†’ how do you avoid corruption?

### 1. ðŸ” Scenario & Requirements
A massive 10GB file is split into 10 chunks. 10 threads process chunks and write to a single `output.txt`.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph TD
    Chunks[File Chunks 1-10] --> Workers[10 Threads]
    Workers --> Buffer[Memory Mapped Buffer / RandomAccessFile]
    Buffer --> Disk[Exact File Offset]
```

### 3. ðŸ”„ Implementation Details
- **RandomAccessFile**: Don't use a simple `FileWriter`. Use `RandomAccessFile.seek(offset)`.
- **Logic**: Each thread is assigned a specific range `[start, end]` in the output file. Since they write to non-overlapping offsets, they can write in parallel without locks.
- **NIO.2**: Use `FileChannel` with `position` to write concurrently.

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Complexity**: Calculating exact offsets for variable-length lines is hard. Usually best to write to 10 separate files and then "Cat" them at the end.

---

## 20. Multiple requests hitting same endpoint â†’ how do you ensure idempotency?

### 1. ðŸ” Scenario & Requirements
Mobile user with bad network clicks "Pay" -> Timeout -> App retries automatically.
**Goal**: The user is charged exactly once.

### 2. ðŸ—ï¸ Design Flow (HLD)
```mermaid
graph LR
    Client -->|Req + Key: xyz| API
    API -->|Check| Redis{Has xyz?}
    Redis -->|Yes| Cache[Return v1 Response]
    Redis -->|No| Store[Save xyz + Process]
    Store --> DB[(Transactional DB)]
```

### 3. ðŸ”„ Implementation Details
- **Idempotency Key**: The client generates a `request_id` (UUID).
- **Backend**:
    1. Check if `request_id` exists in Redis/DB.
    2. If found, return the **Cached Response** of the first successful processing.
    3. If not found, start processing inside a transaction.
    4. Save the Result mapped to any `request_id` before committing.

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Retention**: How long to keep keys? (Usually 24-48 hours).
- **Architect's Strategy**: Ensure the "Key" is unique to the specific intent (e.g., `order_id` + `transaction_intent`).

---
[⬅️ Back to Index](../../README.md)
