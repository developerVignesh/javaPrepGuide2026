[⬅️ Back to Index](../../README.md)

# Set 8: Concurrency & Performance
## Batch 80: Performance Use-cases (Questions 71-75)

---

## 71. API slow response â†’ how to debug?

### 1. ðŸ” Scenario & Requirements
The "Check Order" API usually takes 200ms but is now taking 5 seconds.
**Goal**: Identify the exact location of the delay (Narrow the Search).

### 2. ðŸ—ï¸ Debugging Flow (HLD)
```mermaid
graph TD
    Start[Slow API] --> Metric[Check APM: NewRelic/Dynatrace]
    Metric -->|Database| DB[Slow SQL / Lock Contention]
    Metric -->|Downstream| API[Slow 3rd Party / Microservice]
    Metric -->|Local CPU| CPU[Heavy Logic / GC Pauses]
    Metric -->|I/O| Disk[Disk Latency / Log writing]
    Metric -->|None| Network[Network Congestion / DNS]
```

### 3. ðŸ”„ Step-by-Step Playbook
1. **Differentiate**: Is it slow for *everyone* or just one user?
2. **Trace-ID**: Look at the Distributed Tracing logs. Where is the "Gaps" in time?
3. **Database**: Check the "Slow Query Log." Is there a missing index?
4. **Network**: Use `curl -v` or `traceroute` to see if the delay is in the handshake or the response transfer.

---

## 72. High CPU usage â†’ root causes?

### 1. ðŸ” Scenario & Requirements
CPU usage on your 4-core machine is at 95% constantly.

### 2. ðŸ—ï¸ Debugging Flow (LLD)
```mermaid
graph LR
    CPU[High CPU] -->|Thread Dump| Analysis[Check Runnable Threads]
    Analysis -->|Business Code| Math[Calculations / String Manipulation]
    Analysis -->|Garbage Collector| GC[Memory Pressure / Frequent Full GC]
    Analysis -->|Spin-locks| Locks[CAS Retries / Atomic Contentions]
    Analysis -->|JSON/XML| Serialization[Large Payload Encoding]
```

### 3. ðŸ”„ How to Fix
- **If GC-bound**: Increase heap size or optimize memory allocation (Avoid creating millions of short-lived objects).
- **If Method-bound**: Use a profiler (Async Profiler) to see which method is on top of the "Flame Graph."
- **If Context-Switching**: You have too many active threads. Reduce the thread pool size.

---

## 73. High memory usage â†’ what to check?

### 1. ðŸ” Scenario & Requirements
Application memory (Heap) keeps growing until the process crashes with `OOM`.

### 2. ðŸ—ï¸ Debugging Flow (LLD)
```mermaid
graph TD
    Start[High Memory] --> HeapDump[Generate .hprof file]
    HeapDump --> Tool[MAT - Memory Analyzer Tool]
    Tool -->|Leaking| Static[Static Collections/Collections]
    Tool -->|Bloated| Cache[Oversized Local Cache]
    Tool -->|Session| Sticky[Unauthorized Session Persistence]
```

### 3. ðŸ”„ Implementation Details
1. **Analyze Objects**: Are there 1,000,000 instances of `String`? Where are they coming from?
2. **Path to GC Root**: See what is preventing these objects from being garbage collected.
3. **Common Culprit**: A `HashMap` where keys are objects that don't implement `equals()` and `hashCode()` correctly, causing duplicate entries forever.

---

## 74. Frequent GC â†’ what could be wrong?

### 1. ðŸ” Scenario & Requirements
The logs show "Stop the World" pauses every 2 seconds.

### 2. ðŸ—ï¸ Debugging Flow (LLD)
```mermaid
graph LR
    GC[Frequent GC] -->|High Allocation Rate| Eden[Eden Space fills too fast]
    GC -->|Long Pauses| OldGen[Objects promoting to Old Gen]
    GC -->|Fragmentation| CMS[Compaction issues]
```

### 3. ðŸ”„ How to Optimize
- **Reduce Allocation**: Reuse objects (Object Pooling) or use primitive arrays instead of `ArrayList<Integer>`.
- **Tune Heap**: Resize **Young Gen** vs **Old Gen**. If objects die young, a larger Eden space will prevent them from being promoted to Old Gen unnecessarily.
- **Switch Parallel GC**: If throughput is the goal, use Parallel GC. If low latency is the goal, use **ZGC**.

---

## 75. DB query slow â†’ how to optimize?

### 1. ðŸ” Scenario & Requirements
`SELECT * FROM orders WHERE user_id = ?` is taking 2 seconds for a table with 10M rows.

### 2. ðŸ—ï¸ Optimization Flow (LLD)
```mermaid
graph TD
    Query[Slow Query] -->|EXPLAIN| Plan[Check SQL Execution Plan]
    Plan -->|Seq Scan| Index[MISSING INDEX: Add index on user_id]
    Plan -->|Index Scan| Stats[Outdated Stats: RUN ANALYZE]
    Plan -->|Join| JoinOpt[Use Better Join order]
    Plan -->|N+1| Batch[Use JOIN FETCH or Batching]
```

### 3. ðŸ”„ Practical Optimization
1. **Covering Index**: Create an index that includes the columns in your SELECT clause (so the DB doesn't have to touch the "Data" pages at all).
2. **Pagination**: Never fetch `*`. Use `LIMIT 20 OFFSET 100`.
3. **Read Replica**: Move heavy `GET` queries to a separate database instance.
4. **Denormalization**: If you are joining 10 tables, consider duplicating some data into one table to avoid Jons.

---
[⬅️ Back to Index](../../README.md)
