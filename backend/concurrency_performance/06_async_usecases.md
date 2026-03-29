[⬅️ Back to Index](../../README.md)

# Set 8: Concurrency & Performance
## Batch 78: Async & Thread Pool Use-cases (Questions 51-60)

---

## 51. API calling 10 downstream services â†’ how to parallelize?

### 1. ðŸ” Scenario & Requirements
A "Dashboard" API needs data from 10 different Microservices. If calling sequentially, latency is unacceptable (e.g., 200ms * 10 = 2 seconds).
**Goal**: Call all 10 in parallel and merge results. Latency should be ~200ms (the slowest service).

### 2. ðŸ—ï¸ Design Flow (HLD)
```mermaid
graph LR
    API[Dashboard API] -->|Fan Out| S1[User Svc]
    API -->|Fan Out| S2[Order Svc]
    API -->|Fan Out| S3[Product Svc]
    S1 & S2 & S3 -->|Fan In| Aggregator[Join All]
    Aggregator --> Response[JSON Result]
```

### 3. ðŸ”„ Implementation Details
- **CompletableFuture.allOf()**:
```java
List<CompletableFuture<Response>> futures = services.stream()
    .map(svc -> CompletableFuture.supplyAsync(() -> svc.call()))
    .collect(Collectors.toList());

CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
    .thenApply(v -> futures.stream().map(f -> f.join()).collect(Collectors.toList()));
```
- **Virtual Threads (Java 21)**: Use a `StructuredTaskScope`. It allows writing concurrent code that *looks* like sequential code but runs in parallel efficiently.

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: If 1 service fails, should the whole API fail? (Solution: Use `.handle()` to return empty/default data for failed services).

---

## 52. Batch job processing â†’ thread pool design?

### 1. ðŸ” Scenario & Requirements
Processing 1 Million records from a CSV.
**Goal**: Maximum throughput without crashing the system.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph LR
    Source[File Chunks] -->|Submit| Pool{Fixed Thread Pool}
    Pool -->|Work| T1[Worker 1]
    Pool -->|Work| T2[Worker 2]
    T1 & T2 -->|Result| Store[(Database)]
```

### 3. ðŸ”„ Implementation Details
- **Thread Pool Selection**: Use a `FixedThreadPool` with a size of `CORES * 2` (assuming some I/O wait). 
- **Queueing**: Use a **Bounded Queue** (e.g., 5000 records). 
- **Backpressure**: Use `CallerRunsPolicy` rejection handler so that if the pool is full, the file-reader (producer) starts processing records itself, naturally slowing down the intake.

---

## 53. Email sending system â†’ async or sync?

### 1. ðŸ” Scenario & Requirements
Registration API finishes. Now send "Welcome Email".
**Goal**: Give the user a "Success" response immediately. Don't make them wait for SMTP server connection (which can take 1-3 seconds).

### 2. ðŸ—ï¸ Design Flow (HLD)
- **Synchronous**: User waits -> Connect to SMTP -> Send -> Response. (Slow).
- **Asynchronous**: User receives Response -> Task added to Queue -> Worker sends email later. (Fast).

### 3. ðŸ”„ Selection Decision
**Always Asynchronous.** SMTP is notoriously slow and unreliable. 
- **Implementation**: Use `@Async` in Spring Boot or send a message to a **RabbitMQ** queue to ensure the email is sent even if the main app restarts.

---

## 54. Slow external API â†’ how to avoid blocking threads?

### 1. ðŸ” Scenario & Requirements
Calling a 3rd party shipping API that often takes 5+ seconds to respond. 
**Goal**: Don't let these "slow calls" consume all 200 server threads, causing a total outage for other users.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph LR
    User --> API[My Service]
    API -->|Async Call| External[Slow API]
    API -->|Free Thread| User
    External -- Done -->|Callback| API
```

### 3. ðŸ”„ Implementation Details
- **Non-blocking Client**: Use **WebClient** (Spring WebFlux) or **AsyncHttpClient**.
- **Separate Pool**: Isolate these calls into a dedicated `ExecutorService` (Bulkhead Pattern). If the "Shipping Pool" is full, only shipping features break, not the login/catalog.

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Mistake**: Using the same `@Async` pool for everything. One slow partner can then take down your whole app.

---

## 55. High request load â†’ how to size thread pool?

### 1. ðŸ“Œ Definition & Concept
Thread pool sizing depends on whether the task is **CPU-bound** or **IO-bound**.

### 2. ðŸ—ï¸ Calculation Logic
- **CPU-bound (Calculation, Compressing)**: `Number of CPU Cores + 1`. More threads will only increase context-switching overhead.
- **IO-bound (DB, API, Files)**: `Number of Cores * (1 + Wait_Time/Service_Time)`. Since threads spend most time waiting for network, we can have hundreds of threads sharing the same cores.

### 3. ðŸ”„ Production Tip
Most environments use a safe default of **200 threads** (Tomcat default). Monitor **Thread CPU Usage** and **Queue Depth** in Grafana to tune this number.

---

## 56. CPU-bound vs IO-bound â†’ thread strategy?

### 1. ðŸ—ï¸ Comparison Matrix
| Aspect | **CPU-Bound** | **IO-Bound** |
| :--- | :--- | :--- |
| **Example** | Image processing, Hashing | Database queries, API calls |
| **Limiting Factor** | CPU clock cycles | Network/Disk speed |
| **Thread Count** | Small (Core count) | Large (100 - 1000) |
| **Context Switch** | Lethal (Hurts perf) | Acceptable (Happens during wait) |

### 2. ðŸ”„ HLD/LLD Tip
In a microservice, if you are doing both (e.g., fetching 100 rows and then doing complex heavy math), **Split them.** Fetch in one service, and use a dedicated "Processing Service" with a different thread configuration for the math.

---

## 57. Parallel DB calls â†’ when is it harmful?

### 1. ðŸ” Scenario & Requirements
A single request tries to fire 50 SQL queries in parallel in a `CompletableFuture.allOf()`.

### 2. ðŸ›‘ The Harm
1. **Connection Exhaustion**: If each request takes 50 connections, a server with 100 requests will need a pool of 5000 connections (Most DBs like MySQL crash under this count).
2. **Context Latency**: The overhead of managing 50 threads and merging results might exceed the speed of one optimized SQL query with Joins.
3. **Internal Locks**: If queries are updating the same table, they will block each other at the database lock level anyway.

### 3. ðŸ”„ Best Practice
**Optimize the SQL first.** Use `IN (...)` or `JOIN` to get data in 1 round trip instead of parallelizing 50 small trips.

---

## 58. File processing pipeline â†’ how to design async flow?

### 1. ðŸ” Scenario & Requirements
Ingesting a million images: Upload -> Resize -> Watermark -> Store.

### 2. ðŸ—ï¸ Design Flow (HLD)
```mermaid
graph LR
    Input --> S1[Resize Svc] -->|Queue| S2[Watermark Svc] -->|Queue| S3[Storage Svc]
```

### 3. ðŸ”„ Implementation Details
- **Staged Event-Driven Architecture (SEDA)**: Instead of one thread doing all 3 steps, each step has its own thread pool and queue.
- **Benefits**: If `Watermark` is slow, only its queue fills up. The `Resize` step can continue working independently.

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Observability. It's hard to track one specific image as it hops through different threads. Use **Trace-IDs** in your logs.

---

## 59. Timeout handling in async calls â†’ how?

### 1. ðŸ“Œ Definition & Concept
In async programming, if the producer never completes, the consumer might wait forever, causing a memory leak.

### 2. ðŸ”„ Implementation Details
- **CompletableFuture (Java 9+)**:
```java
future.orTimeout(2, TimeUnit.SECONDS); // Fails after 2s
```
- **WebClient**:
```java
client.get().uri("/data").retrieve().bodyToMono(String.class).timeout(Duration.ofSeconds(2));
```

### 3. âš–ï¸ Production Consideration
**Always set timeouts.** A system without timeouts is a system that will eventually hang and die.

---

## 60. Retry mechanism with async calls â†’ how to implement?

### 1. ðŸ“Œ Definition & Concept
If an async call fails due to a network glitch, we should retry.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph TD
    Call[Async Call] --> Success[Done]
    Call -->|Fail| Auth{Transient?}
    Auth -->|Yes| Delay[Wait 1s] --> Call
    Auth -->|No| Err[Final Error]
```

### 3. ðŸ”„ Implementation Details
- **Resilience4j**: The industry standard for Java.
```java
Retry retry = Retry.ofDefaults("myService");
Callable<String> callable = Retry.decorateCallable(retry, () -> myService.call());
```
- **Exponential Backoff**: Don't retry immediately. Wait 1s, then 2s, then 4s to let the downstream system recover.

---
[⬅️ Back to Index](../../README.md)
