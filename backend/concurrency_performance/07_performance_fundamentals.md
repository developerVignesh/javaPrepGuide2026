[⬅️ Back to Index](../../README.md)

# Set 8: Concurrency & Performance
## Batch 79: Performance Fundamentals (Questions 61-70)

---

## 61. What is latency vs throughput?

### 1. ðŸ“Œ Definition & Concept
- **Latency**: The time taken to complete a single operation (e.g., 20ms for an API call).
- **Throughput**: The number of operations completed per unit of time (e.g., 5000 Requests Per Second - RPS).

### 2. ðŸ—ï¸ Performance Diagram
```mermaid
graph TD
    User[1 User] --> Latency{100ms}
    Latency --> Result[Response]
    Users[1000 Users] --> Throughput{5000 RPS}
    Throughput --> Results[Processed Responses]
```

### 3. ðŸ”„ Real-world Relationship
Increasing throughput (by adding more concurrent users) often **increases latency** because threads wait for CPU/Locks. The goal of performance tuning is to find the "Sweet Spot" where throughput is maximized without latency exploding.

### 4. âš–ï¸ Senior Tip
When an interviewer says "The system is slow," ask: "Are you talking about the latency of one request, or the overall throughput of the cluster?" The fixes are completely different.

---

## 62. What are common performance bottlenecks?

### 1. ðŸ“Œ Definition & Concept
A bottleneck is the "narrowest point" in your system that limits overall capacity.

### 2. ðŸ” Common Examples
1. **CPU**: Heavy math, JSON parsing, frequent GC.
2. **Memory**: Large caches, memory leaks (leading to GC thrashing).
3. **I/O**: Slow Database queries, slow disk writes, slow 3rd party APIs.
4. **Locks**: High contention on a global `synchronized` block.
5. **Database**: Missing indices, connection pool exhaustion.

---

## 63. CPU-bound vs IO-bound tasks?

### 1. ðŸ—ï¸ Comparison Matrix
- **CPU-Bound**: The task finish time depends on the CPU speed (e.g., Image filters, Data encoding). 
- **IO-Bound**: The task finish time depends on how long we wait for Data to arrive from Network/Disk (e.g., REST calls, SQL queries).

### 2. ðŸ”„ HLD/LLD Strategy
- For CPU-bound: Vertical scale (Faster CPU).
- For IO-bound: Horizontal scale (More instances) and use **Non-blocking IO** (Netty).

---

## 64. What is caching and why important?

### 1. ðŸ“Œ Definition & Concept
Caching is storing copies of data in a high-speed storage layer (RAM) to avoid expensive re-computations or slow DB disk reads.

### 2. ðŸ—ï¸ Design Flow (HLD)
```mermaid
graph LR
    App -->|Check| RAM[(Local Cache: 1ms)]
    RAM -- Miss --> DB[(Postgres: 100ms)]
    DB -->|Store| RAM
```

### 3. ðŸ” Importance
- **Latency**: Reduces user wait time from 500ms to 5ms.
- **Cost**: Reduces the number of expensive DB queries, allowing you to use smaller DB instances.
- **Availability**: If the DB is down, you can still "Read" from the cache for a while.

---

## 65. What is cache eviction strategy?

### 1. ðŸ“Œ Definition & Concept
Since RAM is finite, we must decide which old data to throw away when the cache is full.

### 2. ðŸ—ï¸ Common Strategies
1. **LRU (Least Recently Used)**: Toss the item that hasn't been touched for the longest time. (Most common).
2. **LFU (Least Frequently Used)**: Toss the item that was used the fewest number of times.
3. **FIFO (First-In, First-Out)**: Toss the oldest item.
4. **TTL (Time To Live)**: Toss items after X minutes regardless of use.

### 3. âš–ï¸ Common Mistakes
- **Mistake**: Not setting an eviction policy. The app will eventually crash with `OutOfMemoryError` as the cache grows forever.

---

## 66. What is connection pooling?

### 1. ðŸ“Œ Definition & Concept
Creating a new TCP connection to a database (TCP Handshake + SSL) takes ~100ms. A pool keeps 10-50 connections "always open."

### 2. ðŸ—ï¸ Lifecycle Diagram
```mermaid
graph LR
    App -->|Borrow| Pool[Hikari CP]
    Pool -->|Active| DB[(Postgres)]
    App -->|Return| Pool
```

### 3. ðŸ”„ Production Tip
Use **HikariCP**. It is the fastest Java connection pool and handles "Dead connection" detection automatically.

---

## 67. What is thread pool tuning?

### 1. ðŸ” Scenario & Requirements
Your app is slow under load. Should you increase the thread pool size?

### 2. ðŸ—ï¸ Tuning Logic
1. **CPU Limit**: If CPU is at 90%, increasing threads will **hurt** performance (due to context switching). 
2. **Waiting threads**: If CPU is at 10% but latency is high, you likely have threads waiting for I/O. Increase the pool size.
3. **Queue depth**: If the queue is always full, your consumers (workers) are too slow. Scale horizontally.

---

## 68. What is GC pause and why it matters?

### 1. ðŸ“Œ Definition & Concept
A "Stop the World" (STW) pause is when the JVM stops all application threads to safely move objects in memory (Garbage Collection).

### 2. ðŸ—ï¸ Impact Diagram
```mermaid
graph LR
    App[Running: 100ms] --> Pause[GC Pause: 500ms]
    Pause --> App[Running: 100ms]
    Note right of Pause: Latency Spikes!
```

### 3. ðŸ”„ Selection Decision
- **G1GC**: Good for general purpose (Balances pause time vs throughput).
- **ZGC / Shenandoah**: Ultra-low pause (<1ms) for high-latency-sensitive trading systems.

---

## 69. What is memory leak in Java?

### 1. ðŸ“Œ Definition & Concept
A memory leak occurs when the program holds references to objects that are no longer needed. Since they are still "reachable," the GC cannot collect them.

### 2. ðŸ” Common Root Causes
- **Static Maps**: Storing data in a static `HashMap` and never removing it.
- **Unclosed Resources**: Not closing DB connections or Sockets.
- **Inner Classes**: Anonymous inner classes holding an implicit reference to the outer class.
- **ThreadLocal**: Forgetting to call `remove()` at the end of a request thread.

---

## 70. What is profiling?

### 1. ðŸ“Œ Definition & Concept
Profiling is the act of using a tool (Profiler) to measure where your code spends the most time/memory in a real running environment.

### 2. ðŸ› ï¸ Common Tools
- **JProfiler / YourKit**: Heavyweight, detailed.
- **VisualVM / JConsole**: Built-in with JVM.
- **Java Mission Control (JMC)**: Excellent for production analysis with low overhead.
- **async-profiler**: The best for Flame Graphs (visualizing CPU usage).

### 3. ðŸ”„ Implementation Details
1. **Sampling**: Looking at the stack traces every 10ms.
2. **Instrumentation**: Modifying bytecode to timing every method call (Higher overhead).
3. **Senior Tip**: Profiling is the **only scientific way** to fix performance. Never "Guess" where the slow code is.

---
[⬅️ Back to Index](../../README.md)
