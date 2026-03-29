[⬅️ Back to Index](../../README.md)

# Set 6: High-Level Design (HLD)
## Batch 66: Real-World Scenarios II (Questions 31-40)

---

## 31. How would you design a **rate-limited login / authentication system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: User login, Password hashing, Multi-factor Auth (MFA), Token issuance (JWT).
- **Non-Functional**: **Security** (Prevent Brute force), Availability, Low Latency.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Brute Force Protection**: Block account after 5 failed attempts or IP after 100 requests.
- **Latency**: Login response < 300ms (to include hashing + DB check).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    Client -->|POST /login| RL[Rate Limiter: Redis]
    RL -->|Pass| AuthSvc[Auth Service]
    AuthSvc -->|Verify| UserDB[(User DB: Hashes)]
    AuthSvc -->|Update Stats| StatDB[(Redis: Failed Attempts)]
    AuthSvc -->|Generate| JWT[JWT Generator]
    AuthSvc -->|Notify Failure| Email[Notification Svc]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Algorithm**: **BCrypt** or **Argon2** for hashing (slow by design to prevent cracking).
- **Rate Limit Flow**: Redis stores `login_attempt:{user_id}:count`. If count > 5, return `423 Locked`. 
- **Handling Login**: Verify hash -> If FAIL, increment Redis counter -> If SUCCESS, clear Redis counter and issue JWT.
- **Edge cases**: **Distributed Brute Force.** Thousands of IPs attacking one account (Lock by Account-ID). One IP attacking thousands of accounts (Lock by IP).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Lockout Duration**: Exponential backoff (1 min, 5 min, 15 min).
- **Trade-off**: "Security" vs "Frustration." A user forgetting their password shouldn't be locked out for a whole day.
- **Architect Strategy**: Use a **Stateless Gateway** to handle initial IP-based rate limiting before the request even hits the Auth Service.

---

## 32. How would you design a **ticket booking system** for movies or flights?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Search shows, Seat selection, Transactional Booking, Payment, Cancelation.
- **Non-Functional**: **High Consistency** (No double-booking), High Throughput during new releases (e.g., Avengers).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Scaling**: 100k users hitting a single "Popular Movie" simultaneously.
- **Goal**: Seat Locking must be temporary (10 mins).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    User --> Search[Search Svc]
    User --> Book[Booking Svc]
    Book --> LockSvc[Distributed Lock: Redis]
    Book --> OrderDB[(Order SQL DB)]
    Book --> Payment[Payment Svc]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Concurrency Control**: Use **Optimistic Locking** in DB: `UPDATE seat SET status='LOCKED' WHERE id=? AND status='AVAILABLE'`.
- **Flow**: User selects seat -> Call `LockSvc` (Redis SETNX for 10 min) -> User Pays -> Update DB to 'BOOKED' -> Generate Ticket -> If Payment fails or timeout, Redis key expires and seat returns to market.
- **Edge cases**: **The Thundering Herd.** Thousands of requests for seat #1. Use **Fair Queueing** or **Virtual Waiting Room** pattern.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: High Availability vs. Consistency. For money/seats, we **Must** choose Consistency (CP system).
- **Production Choice**: Use **Relational Database** for ACID. Redis serves as the "Fulfillment Buffer."

---

## 33. How would you design a **hotel booking system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Room availability, Pricing (dynamic), Booking, Check-in management.
- **Non-Functional**: High availability, Scalability for global search.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Difference from Movies**: Hotel inventory is "Quantity-based" (e.g., 5 Deluxe rooms) rather than "Specific Seat-based."
- **Search Traffic**: 1000 searches per 1 booking.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Inventory DB**: `room_id, date, total_count, booked_count`.
- **Indexing**: Search results indexed in **Elasticsearch** (Fast search by Location/Price/Stars).

### 4. ðŸ”„ Data Flow & Implementation Details
- **Booking Path**: `UPDATE inventory SET booked_count = booked_count + 1 WHERE room_id = ? AND date IN (?) AND booked_count < total_count`.
- **Search Path**: Redis caches availability for the next 30 days to save DB pressure.
- **Edge cases**: **Overbooking**. Airlines and some hotels intentionally overbook. The system must support a "Waiting List."

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: **Strict vs. Loose Inventory.** For a 5-star hotel, strict is best. For low-cost hostels, loose (eventual consistency) might be okay for speed, followed by manual reconciliation.
- **Architect's Strategy**: Use a **Microservices per Region** model to keep latency low for global travelers.

---

## 34. How would you design a **coupon / discount engine**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Create coupons, Validate eligibility (User-specific, Category-specific), Usage limits (Max 1000 uses), Multi-coupon logic.
- **Non-Functional**: Extremely Low Latency (Checkout time!), Highly scalable.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: A coupon should not be used 1001 times if the limit is 1000 (Race condition prevention).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    Checkout --> RuleEng[Rule Engine Svc]
    RuleEng --> Cache[(Redis: Counter & Code)]
    RuleEng --> DB[(Metadata SQL)]
    RuleEng --> History[(Usage Log DB)]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Validation**: Check against rules (Is it expired? Does the cart have > $50?).
- **Concurrency**: Use **Redis DECR** to manage usage limits in real-time with atomic operations.
- **Flow**: Input Code -> Check Redis (Rule + Current Count) -> If Valid -> Return Discount -> If User completes Order -> Commit usage to SQL.
- **Edge cases**: **Multi-stacking.** If User applies "WELCOME10" and "SUMMER50," the logic must decide if they are additive or if only the highest applies.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Speed vs. Verification. Checking "Is this user's first order?" requires a DB scan. (Solution: Keep a `is_first_order` flag on the Redis User Profile).
- **Architect choice**: Use a **Durable Scripting Engine** (like Drools or a Lua script in Redis) to maintain flexible business rules without redeploying code.

---

## 35. How would you design a **wallet / rewards points system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Credit/Debit money/points, Transaction History, Balance check, Snapshotting.
- **Non-Functional**: **Auditability**, No balance duplication, Durability.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Golden Rule**: **Never store balance as a single mutable column.**

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Database**: Double-entry ledger (Every transaction has a From-Account and To-Account).
- **Table**: `transactions (id, user_id, type, amount, status, timestamp)`.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Balance Calculation**: `SUM(amount) GROUP BY user_id`. For performance, use a **Balance Snapshot** table updated via background jobs or triggers.
- **Handling Race conditions**: If two $10 transactions happen simultaneously, the ledger handles them as two rows, preventing the "Lost Update" of a single counter.
- **Edge cases**: **Reconciliation**. Nightly job that sums all transactions and verifies they match the user's current snapshot balance.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Availability vs. Integrity. If the Wallet DB is down, the payment MUST fail. This is one of the few places where "Offline Mode" is not allowed.
- **Production Choice**: **Multi-AZ Replication** for the Database.

---

## 36. How would you design a **search suggestion / autocomplete system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Top 10 suggestions, High throughput, Spell-correction, trending queries.
- **Non-Functional**: **Ultra-Low Latency** (< 10ms for UI feel), Scalability.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Traffic**: Every keypress is a request. 10 characters = 10 requests / user.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    User -->|Type| API[Autocomplete Svc]
    API -->|Prefix Search| Trie[(Distributed Trie: Redis/Memory)]
    Logs[Query Logs] --> Analytic[Aggregator Svc]
    Analytic -->|Update Frequencies| Trie
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Data Structure**: **Trie (Prefix Tree)**. Each node stores the frequency of children. 
- **Storage**: Store the Trie in RAM (using **Redis Sorted Sets (ZSET)** or a custom in-memory structure). 
- **Optimization**: **Sampling**. Don't log every search; log 1 out of 100 for analytics to save CPU.
- **Edge cases**: **Breaking News**. If thousands of people suddenly search "Eartquake," the Trie must update quickly (use a "Trending" buffer).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Freshness" vs "Speed." Rebuilding the Trie every 1 second is slow. Rebuilding every 5 minutes is fast but misses trending items.
- **Production Choice**: Most modern systems use **Elasticsearch Suggested API** which uses FST (Finite State Transducers) for optimized memory.

---

## 37. How would you design a **product recommendation system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: "Recommended for you," "Frequently bought together," Personalized home page.
- **Non-Functional**: High availability, Scalability, "Cold start" handling.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Challenge**: Processing petabytes of user behavior.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Online (Real-time)**: Fetch pre-calculated Recs from Redis.
- **Near-line**: Process recent clicks (via Kafka -> Flink) to update Recs.
- **Offline (Batch)**: Large-scale ML models (Spark/TensorFlow) run on Data Lake.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Algorithm**: **Collaborative Filtering** (People who liked A also liked B).
- **Flow**: User clicks Item A -> Event to Kafka -> Offline Job calculates similarity -> Populate "Related Items" in DB.
- **Edge cases**: **Cold Start**. New user has no history. (Solution: Show popular/trending items by default).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Accuracy vs. Latency. Pre-calculation is fast. Real-time inference is more accurate but slow.
- **Architect's choice**: **Hybrid approach.** Pre-calculate most items, use real-time logic for small "Contextual" adjustments.

---

## 38. How would you design a **document processing pipeline**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Upload PDF/DOCX -> Extract text -> Perform OCR -> Store in Database/Search.
- **Non-Functional**: High reliability (don't lose docs), Scalability.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Large files shouldn't crash workers. 100MB PDF might takes 2 mins to OCR.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Ingestion**: S3 Upload Event.
- **Queue**: Kafka / SQS topic per stage (OCR-Topic, NLP-Topic).
- **Workers**: Decoupled consumer clusters.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Message Chaining**: 
    1. S3 Event -> Worker A (Text Extract) -> Kafka-2.
    2. Kafka-2 -> Worker B (Translation/NLP) -> Kafka-3.
    3. Kafka-3 -> Worker C (Save to DB).
- **Edge cases**: **Poison Pill**. A corrupt PDF that crashes Worker A. (Solution: Dead Letter Queue - DLQ).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Throughput vs. Latency. We prioritize processing 100,000 docs over a single doc finishing in sub-second time.
- **Production Choice**: **Horizontal Scaling.** If the OCR queue is growing, spin up 50 more OCR-workers.

---

## 39. How would you design a **background job processing system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Schedule job (delayed), Recurring jobs (Cron), Job status tracking, Retries.
- **Non-Functional**: High scalability, Fault Tolerance, "Exactly Once" or "At least once" delivery.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: If a worker dies mid-job, the job must be picked up by another.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    API[Job API] --> Queue[(Redis / RabbitMQ)]
    Queue --> Scheduler[Scheduler Svc]
    Scheduler --> Workers[Worker Fleet]
    Workers -->|Update| DB[(Job Audit DB)]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Ack Mechanism**: Worker pulls job -> Marks as "In Progress" -> Finishes -> Sends "ACK" -> Job deleted. 
- **Timeouts**: If a job stays "In Progress" for 10 mins without ACK, the Scheduler puts it back in the queue (Watchdog pattern).
- **Implementation**: **Redis Sorted Sets** for delayed jobs (where score = `execution_time`).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Polling vs. Push. Workers polling the DB can be high load. Use **Redis BLPOP** for efficient long-polling.
- **Architect Choice**: Use **Quartz** (Java) for complex scheduling or **Temporal.io** for complex, multi-step long-running workflows.

---

## 40. How would you design a **log aggregation and monitoring system**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional**: Collect logs from 1000 nodes, Index for search, Real-time dashboards, Alerting on errors.
- **Non-Functional**: High ingestion throughput, Durability (don't lose logs during outage).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Scale**: 10 TB of logs/day.
- **Search**: Should be fast even for older logs.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    Nodes[Nodes A, B, C] --> Agent[Fluentd / Logstash]
    Agent --> Buff{Kafka}
    Buff --> Indexer[Elasticsearch]
    Indexer --> UI[Kibana / Grafana]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **The "ELK" Stack**: Elasticsearch (Store), Logstash (Collect), Kibana (Visualize).
- **Retention**: **Hot-Warm-Cold Architecture.** Keep last 7 days in fast SSD (Hot), 30 days in spinning disk (Warm), and 1 year in S3 (Cold).
- **Edge cases**: **Log volume spikes.** If service A starts logging 100x more, it can crash the whole cluster. (Solution: Kafka acts as the back-pressure buffer).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Collect Everything" vs. "Sampling." If you log every `DEBUG` message in production, you pay more for cloud storage than servers.
- **Production Choice**: Use **Structured Logging** (JSON) from day one. It makes searching and alerting much easier.

---
[⬅️ Back to Index](../../README.md)
