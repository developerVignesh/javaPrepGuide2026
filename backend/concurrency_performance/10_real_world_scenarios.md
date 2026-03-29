[⬅️ Back to Index](../../README.md)

# Set 8: Concurrency & Performance
## Batch 82: Real-World Scenarios (Questions 86-100)

---

## 86. System slows under load â†’ what steps to debug?

### 1. ðŸ” Scenario & Requirements
Traffic increases by 2x. CPU is fine, but p99 latency goes from 100ms to 2s.

### 2. ðŸ—ï¸ Debugging Flow (HLD)
```mermaid
graph TD
    Start[Slow Under Load] -->|Check| Pool[Connection Pool Exhaustion?]
    Start -->|Check| Q[Thread Pool Queue Depth?]
    Start -->|Check| Lock[Lock Contention: Monitoring Thread States]
    Start -->|Check| GC[Minor GC frequency?]
```

### 3. ðŸ”„ The Playbook
1. **Thread Dump**: Look for threads in `BLOCKED` state. If 90% of threads are waiting for one object lock, you have a contention issue.
2. **Resource Metrics**: Check "Pool Active Connections." If it's hitting the max limit, your app is waiting for the DB.
3. **Queue Monitoring**: If your `ThreadPoolExecutor` queue is growing, your workers are too slow for the ingestion rate.

---

## 87. High traffic spike â†’ how to handle?

### 1. ðŸ—ï¸ Performance Strategy Diagram
```mermaid
graph LR
    Spike[Sudden 10x Load] -->|Immediate| Scale[Auto-Scaling: Up instances]
    Scale -->|Next| Shed[Load Shedding: Reject non-critical requests]
    Shed -->|Safeguard| Caching[Aggressive Edge Caching]
    Caching -->|Final| Async[De-prioritize background tasks]
```

### 2. ðŸ” Practical Steps
- **Rate Limiter**: Drop excess traffic early at the API Gateway.
- **Bulkheads**: Isolate the spike. If the "User Profile" service is spiking, don't let it crash the "Checkout" service.
- **Degrade Gracefully**: Show static/cached data instead of real-time personalizations to reduce DB load.

---

## 88. API timeout issues â†’ root causes?

### 1. ðŸ” Potential Culprits
1. **Socket Timeout**: Downstream API is too slow.
2. **Connect Timeout**: Network is congested or the target server is down.
3. **Queue Wait**: Your task stayed in the Thread Pool queue so long that the client's timeout expired before you even started.
4. **Proxy Timeout**: Nginx or Load Balancer closed the link before the Java app sent a byte.

---

## 89. Memory leak in production â†’ how to identify?

### 1. ðŸ” Senior Diagnostics
1. **Trend**: Does Memory usage after full GC keep increasing over time (Sawtooth pattern)?
2. **Dump**: Capturing a **Heap Dump** `.hprof`.
3. **Compare**: Compare two dumps taken 1 hour apart. Look for objects that increased significantly but should have been cleaned.
4. **Tool**: Use `jcmd <pid> GC.class_histogram` for a quick live view without a full dump.

---

## 90. Thread pool exhaustion â†’ how to fix?

### 1. ðŸ—ï¸ Fix Flow
1. **Expand**: If CPU is low, increase the pool size (`maxPoolSize`).
2. **Optimize**: Decrease the time each thread spends on a task (Profile the code).
3. **Async**: Move slow parts to a separate pool.
4. **Backpressure**: Use `CallerRunsPolicy` to force the request thread to help, which slows down the intake.

---

## 91. Kafka consumer lag â†’ how to solve?

### 1. ðŸ” Scenario & Requirements
Messages are being produced at 1000/sec, but the consumer only processes 100/sec. Lag is growing.

### 2. ðŸ—ï¸ Optimization Flow (LLD)
```mermaid
graph TD
    Lag[Consumer Lag] -->|Scale| Parallel[Increase Partitions + Consumers]
    Lag -->|Batch| BatchFix[Increase max.poll.records]
    Lag -->|Speed| Logic[Optimize processing logic]
    Lag -->|I/O| Async[Process messages in parallel within consumer]
```

### 3. ðŸ”„ How to Fix
- **Partition Scaling**: You can only have as many consumers as partitions. Increase partition count if possible.
- **Multithreading**: Use a thread pool *inside* the consumer to process messages if the order isn't strictly required.

---

## 92. Queue backlog increasing â†’ what to do?

### 1. ðŸ” Diagnostics
Is the backlog due to **Slow Producers** or **Slow Consumers**?
- **Slow Consumer**: Scale horizontally (Add more pods).
- **Fast Producer**: Implement **Rate Limiting** at the source.
- **Bottleneck**: Check if all consumers are blocked on the same Database lock.

---

## 93. Redis cache not helping â†’ why?

### 1. ðŸ” Common Reasons
- **Low Hit Ratio**: You are caching things that are never reused.
- **Serialization Overhead**: Serializing/Deserializing huge JSONs takes more time than a simple SQL query.
- **Network Latency**: Redis is located in a different Region/Zone from the App, adding 50ms of network hop.
- **Key Eviction**: Your TTLs are too short, or your Redis memory is too small, causing data to be wiped out before it's used.

---

## 94. Service latency inconsistent â†’ possible reasons?

### 1. ðŸ” The "Jitter" Factors
- **GC Pauses**: Minor GC every 2s causes latency to jump from 10ms to 100ms.
- **Cold vs Warm**: The first few requests are slow because the JIT compiler hasn't optimized the code yet.
- **Cloud "Steal" Time**: Other VMs on the same physical host are hogging the CPU.
- **Network Retries**: Occasional TCP packet loss causing a 1-second retransmission delay.

---

## 95. System works in dev but slow in prod â†’ why?

### 1. ðŸ—ï¸ Checklist
1. **Data Size**: Dev has 10 rows; Prod has 10M rows. (Index performance O(N) vs O(log N)).
2. **Network**: Dev accesses locally; Prod hops through 3 Firewalls and a VPC Peering.
3. **Concurrency**: Dev is single-user; Prod has 1000 concurrent threads competing for DB connections.
4. **Warm-up**: Prod JIT hasn't optimized the paths yet (Common in first 5 minutes of deployment).

---

## 96. High GC pauses â†’ tuning approach?

### 1. ðŸ—ï¸ Senior Strategy
- **Monitor**: Enable `-Xlog:gc*`.
- **Tune**: If Old Gen is full, increase `-Xmx`. 
- **Optimize**: Check if you are using `long` vs `Long`. Wrappers create objects that the GC has to track.
- **Switch**: Use **Shenandoah GC** for constant <1ms pauses if using Java 11+.

---

## 97. Frequent timeouts in microservices â†’ fix?

### 1. ðŸ—ï¸ Resilience Flow
```mermaid
graph LR
    App -->|Retry| SvcB[Downstream]
    SvcB -->|Slow| CB[Circuit Breaker]
    CB -->|Open| Fallback[Return Default/Cache]
```
- **Circuit Breaker**: Stop calling the slow service for 30 seconds to let it recover.
- **Fallback**: Have a "Plan B" (e.g., return "Service Unavailable" or a cached response).

---

## 98. Duplicate processing in async system â†’ how to avoid?

### 1. ðŸ“Œ Solution: Idempotency
- **Database Unique Constraint**: Use a `unique_id` column.
- **Check-and-Set**: `redis.set(id, "PROCESSED", NX)`. If it returns null, someone else is processing it.

---

## 99. Data inconsistency in distributed system â†’ solution?

### 1. ðŸ—ï¸ Trade-off (CAP Theorem)
- You cannot have Consistency and Availability during a Network Partition.
- **Saga Pattern**: Instead of 2PC (Two-Phase Commit), use a series of local transactions with "Compensating Transactions" if one fails.
- **Real-world**: Accept "Eventual Consistency." The balance update might take 2 seconds to reflect globally.

---

## 100. Design a system that handles 10x traffic without performance drop.

### 1. ðŸ—ï¸ The Multi-Layer Strategy
1. **Layer 1: CDN**: Cache 90% of requests (Images, Static JSON) at the Edge.
2. **Layer 2: Load Balancer**: Horizontal scaling of stateless API nodes.
3. **Layer 3: Async Communication**: Use Kafka for expensive writes.
4. **Layer 4: Database Partitioning**: **Sharding** the database such that no single server handles 100% of the volume.
5. **Layer 5: Observability**: Automated alerting that triggers auto-scaling *before* the system reaches 80% capacity.

### ðŸ’¡ Final Quote
"Performance is not just about making code run faster; it's about making the system fail gracefully when it can't keep up."
---

**Indexing Master Index (README.md) next.**

---
[⬅️ Back to Index](../../README.md)
