[⬅️ Back to Index](../../README.md)

# Set 8: Concurrency & Performance
## Batch 77: Threading & Executors (Questions 41-50)

---

## 41. What is thread pool and why needed?

### 1. ðŸ“Œ Definition & Concept
A thread pool is a managed collection of pre-instantiated, reusable threads. Instead of creating a new thread for every task, tasks are submitted to a queue and picked up by existing threads in the pool.

### 2. ðŸ” Where it is used
Web servers (Tomcat/Jetty), Database connection pools (HikariCP), Batch processing.

### 3. ðŸ—ï¸ Internal Working
```mermaid
graph LR
    Task[Task Submit] --> Queue[Blocking Queue]
    Queue --> Pool[Thread Pool]
    Pool --> T1[Thread 1]
    Pool --> T2[Thread 2]
    Pool --> T3[Thread 3]
    T1 --> Finish[Done]
```

### 4. ðŸ”„ Why is it needed?
- **Resource Management**: Creating a thread consumes ~1MB of stack memory + OS overhead. A pool limits the total number of threads to prevent OOM.
- **Performance**: Eliminates the "Thread Creation Latency," making task startup instantaneous.
- **Stability**: Prevents the system from "Thrashing" under a massive spike of requests.

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Using an `Unbounded Queue` with a fixed pool. This causes the queue to grow indefinitely, leading to memory exhaustion.

---

## 42. What is `ExecutorService`?

### 1. ðŸ“Œ Definition & Concept
An interface that provides methods to manage the progress and termination of asynchronous tasks. It abstracts away the management of the threads themselves.

### 2. ðŸ—ï¸ Component & Class Design (Architecture)
- **ThreadPoolExecutor**: The most flexible implementation.
- **ScheduledThreadPoolExecutor**: For delayed or periodic tasks.
- **Executors**: A factory class to create common pools (`newFixedThreadPool`, `newCachedThreadPool`).

### 3. ðŸ”„ Implementation Details
```java
ExecutorService executor = Executors.newFixedThreadPool(10);
executor.submit(() -> {
    System.out.println("Processing...");
});
executor.shutdown(); // Initiates an orderly shutdown
```

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Production Tip**: **Never use `Executors.newCachedThreadPool()`** for unpredictable loads. It can create an infinite number of threads, crashing your production server. Always use a **Bounded Pool** with a fixed size and custom queue.

---

## 43. Difference between `submit()` and `execute()`?

### 1. ðŸ“Œ Comparison Matrix
| Feature | `execute(Runnable)` | `submit(Runnable/Callable)` |
| :--- | :--- | :--- |
| **Return Value** | void | Returns a `Future<T>` |
| **Exception Handling** | Thread dies if exception is unhandled | Exception is swallowed and only thrown when calling `future.get()` |
| **Source** | From `Executor` interface | From `ExecutorService` interface |

### 2. ðŸ”„ Implementation Details
- Use `execute` for "Fire and Forget" tasks where you don't need a result.
- Use `submit` if you need to know when the task is finished or get a result back.

---

## 44. What is `Future`?

### 1. ðŸ“Œ Definition & Concept
A `Future` represents the **pending result** of an asynchronous computation. It provides a placeholder for a value that will be available at some point in the future.

### 2. ðŸ—ï¸ Lifecycle State
- **isDone()**: True if completed (success or fail).
- **isCancelled()**: True if task was cancelled before completion.

### 3. ðŸ”„ Interaction Flow
```mermaid
sequenceDiagram
    App->>Executor: submit(task)
    Executor-->>App: return Future
    Note right of App: App does other work
    App->>Future: get() - Blocks until done!
    Future-->>App: result
```

### 4. âš–ï¸ Trade-offs & Production Considerations
- **The "Blocking" Problem**: `future.get()` is a **blocking call**. It ties up the calling thread until the async task is done, defeating the purpose of non-blocking programming. (Solution: Use `CompletableFuture`).

---

## 45. What is `CompletableFuture`?

### 1. ðŸ“Œ Definition & Concept
Introduced in Java 8, it is a `Future` that can be **explicitly completed**. It supports functional-style **Chaining** of multiple async tasks without blocking the caller.

### 2. ðŸ” Features
- **Callbacks**: `thenApply`, `thenAccept`.
- **Combination**: `allOf`, `anyOf`, `thenCombine`.
- **Exception Handling**: `exceptionally`, `handle`.

### 3. ðŸ”„ Use-case Diagram
```mermaid
graph LR
    A[Fetch User Info] -->|thenApply| B[Fetch User Orders]
    B -->|thenAccept| C[Send Email]
```

### 4. ðŸ”„ Implementation Details
```java
CompletableFuture.supplyAsync(() -> fetchUser())
    .thenCompose(user -> fetchOrders(user))
    .thenAccept(orders -> sendNotification(orders))
    .exceptionally(ex -> { log.error(ex); return null; });
```

---

## 46. What is non-blocking programming?

### 1. ðŸ“Œ Definition & Concept
A programming model where a thread doesn't wait (sleep) for a long-running operation (like a DB query or Network I/O) to finish. Instead, it registers a "Callback" and moves on to handle other work.

### 2. ðŸ—ï¸ Internal Working
It uses **Event Loops** (like Node.js or Netty). One thread can manage 10,000 active connections because it only "wakes up" for a specific connection when Data arrives on the socket.

### 3. ðŸ”„ Real-world Use Case
A high-throughput API Gateway. If it blocked one thread per request while waiting for downstream microservices, it would run out of memory. By being non-blocking, a 4-core machine can handle 50k concurrent requests.

---

## 47. What is async vs sync execution?

### 1. ðŸ—ï¸ Comparison Matrix
| Type | **Synchronous** | **Asynchronous** |
| :--- | :--- | :--- |
| **Call** | Call blocks until response arrives | Call returns immediately with a placeholder |
| **Thread** | Caller thread is occupied (wait) | Caller thread is immediately free |
| **Complexity** | Low (Linear flow) | High (Callbacks/State management) |
| **Error Handling** | try/catch directly | Handled in callbacks |

### 2. ðŸ”„ HLD/LLD Tip
Use **Sync** for the core business flow where you need an immediate answer (e.g., "Login"). Use **Async** for tasks that can happen "later" (e.g., "Send Welcome Email", "Log Audit Stats").

---

## 48. What is backpressure?

### 1. ðŸ“Œ Definition & Concept
Backpressure is a feedback mechanism where a **Consumer** tells a **Producer** to "Slow down" because it cannot keep up with the incoming volume of data.

### 2. ðŸ—ï¸ Design Flow (HLD)
```mermaid
graph LR
    P[Fast Producer] -->|Send Data| Q[Buffer/Queue]
    Q -->|Process| C[Slow Consumer]
    C -.->|Wait, Buffer Full!| P
```

### 3. ðŸ”„ Implementation Details
- **TCP Layer**: Built-in flow control.
- **Reactive Streams**: Using `request(n)` where the consumer pulls only a specific number of items when ready.
- **Java 21 Virtual Threads**: Simplify this by making blocking "cheap," so natural thread scheduling acts as a backpressure valve.

---

## 49. What is bounded vs unbounded queue?

### 1. ðŸ“Œ Definition & Concept
- **Bounded**: A queue with a fixed capacity (e.g., `ArrayBlockingQueue(100)`). Once full, new items are blocked or rejected.
- **Unbounded**: A queue with practically no limit (e.g., `LinkedBlockingQueue` with no size).

### 2. âš–ï¸ Risk Assessment
- **Unbounded Risk**: Under a sudden traffic spike, the queue grows to millions of items, consuming all RAM and leading to **OutOfMemoryError (OOM)**.
- **Bounded Risk**: Under load, the app might start rejecting new requests, causing "Site Down" feel.

### 3. ðŸ”„ Production Choice
**Always use Bounded Queues.** It's better to fail a few requests (and let the client retry) than to crash the entire server instance for all users.

---

## 50. What happens if thread pool queue is full?

### 1. ðŸ“Œ Definition & Concept
When using a `ThreadPoolExecutor` with a bounded queue and all threads (maxPoolSize) are busy, the **RejectedExecutionHandler** is triggered.

### 2. ðŸ—ï¸ Rejection Policies
1. **AbortPolicy (Default)**: Throws `RejectedExecutionException`.
2. **CallerRunsPolicy**: The thread that submitted the task (e.g., the web server thread) executes it itself. This naturally slows down the producer (Backpressure).
3. **DiscardPolicy**: Silently drops the task. (Dangerous).
4. **DiscardOldestPolicy**: Drops the oldest task in the queue to make room for the new one.

### 3. ðŸ”„ Design Recommendation
Use **CallerRunsPolicy**. It protects the server from crashing and forces the incoming request thread to do the work, effectively rate-limiting the whole system.

---
[⬅️ Back to Index](../../README.md)
