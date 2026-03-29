[⬅️ Back to Index](../../README.md)

# Set 7: Low-Level Design (LLD)
## Batch 71: Real-World LLD II (Questions 81-90)

---

## 81. Design an **in-memory rate limiter** (Token Bucket)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Implement a `RateLimiter` class that allows N requests per second.
- **Algorithm**: **Token Bucket**. A bucket has a max capacity and tokens are added at a constant rate.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Thread-Safety**: Multiple threads in the same process must access the same bucket.
- **Efficiency**: Minimal overhead.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class TokenBucket {
        -maxCapacity: int
        -refillRate: int
        -currentTokens: int
        -lastRefillTime: long
        +allowRequest(tokens): boolean
        -refill()
    }
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Implementation**:
    1. When a request arrives, call `refill()`.
    2. `refill()`: `currentTime - lastRefillTime` * `refillRate`. Update `currentTokens` (capped at max).
    3. If `currentTokens >= 1`, minus 1 and return `true`. Else `false`.
- **Concurrency**: Use `ReentrantLock` or `atomic` variables to prevent over-drawing tokens.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Memory vs. Precision.
- **Architect's Choice**: For single-node apps, an in-memory bucket is perfect. For clusters, see Batch 82.

---

## 82. Design a **distributed rate limiter** (using Redis)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Apply the rate limit across 10 instances of the same service.
- **Storage**: Use Redis for shared counters.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Constraint**: Minimize Redis network calls.
- **Race Condition**: Two nodes checking the same key simultaneously.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Use **Lua Scripts** in Redis to ensure **Atomicity.**

### 4. ðŸ”„ Data Flow & Implementation Details
- **Algorithm**: **Fixed Window** or **Sliding Window Log.**
- **Implementation**:
    1. Send a Lua script to Redis: `key = user_id:minute`.
    2. `INCR key`. If result == 1, `EXPIRE key 60`.
    3. If result > Limit, return error.
- **Distributed Lock**: Not needed if using Lua scripts, as Redis executes Lua scripts as a single atomic unit.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Redis Latency. Every request adds 1-2ms for the Redis check.
- **Production Choice**: Use the **Redisson** library (Java) for built-in distributed rate limiters.

---

## 83. Design a **logging framework** (Logger.log)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Support multiple levels (INFO, ERROR), multiple outputs (Console, File, Cloud), Async logging.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Performance**: Logging shouldn't block the main application thread.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class Logger { -List~Appender~ appenders +log(msg) }
    class Appender { <<interface>> +append(msg) }
    class ConsoleAppender { +append() }
    class FileAppender { +append() }
    Logger *-- Appender
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **Strategy Pattern** for the appenders.
- **Pattern**: **Singleton Pattern** for the Logger instance.
- **Async Implementation**: Use a `BlockingQueue`. The `log()` method puts the message in the queue and returns immediately. A separate worker thread drains the queue and writes to appenders.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Reliability. If the app crashes, items in the queue might be lost. (Solution: Flush on shutdown).

---

## 84. Design a **pub-sub system** (like Kafka/RabbitMQ)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Publishers send messages to a Topic. Multiple Subscribers receive them.
- **Functional**: Subscribe, Unsubscribe, Publish, Message retention.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Throughput**: Support thousands of messages.
- **Decoupling**: Publisher doesn't wait for Subscriber.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class Topic { -List~Subscriber~ subscribers +broadcast(msg) }
    class Subscriber { <<interface>> +receive(msg) }
    class MessageBroker { -Map~name, Topic~ topics +publish(topic, msg) }
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **Observer Pattern.** The `Topic` is the subject.
- **Storage**: Use an internal `ConcurrentHashMap` to store topics and a `CopyOnWriteArrayList` for subscribers to ensure thread-safety during runtime subscription changes.
- **Edge cases**: **Ordering**. Maintaining order of messages in a multi-threaded environment.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Pull vs. Push. Broker pushes to subscribers (RabbitMQ style) or Subscribers pull (Kafka style).

---

## 85. Design a **distributed configuration management system**

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Change flags (e.g., `isSearchEnabled`) in real-time without restarting services.

### 2. ðŸ” Scale, Constraints & Design Goals
- **High Availability**: If the config server is down, clients must use cached values.
- **Watchers**: Clients should be notified immediately when a value changes.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Store**: Etcd, Zookeeper, or Spring Cloud Config.
- **Client Library**: Background thread that polls or listens to a socket.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Implementation**:
    1. Client starts -> Fetches all configs from server.
    2. Caches in a `Map<String, Object>`.
    3. Start a **Long-Polling** request to the server.
    4. Server blocks until a value changes -> Returns update.
    5. Client updates local Map + triggers Listener.
- **Edge cases**: **Encryption**. Secret values (DB passwords) must be encrypted at rest and decrypted only by the client.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Consistency vs. Availability. (Standard CP system).
- **Mistake**: Not having a "Default" configuration file bundled inside the JAR as a fallback.

---

## 86. Design a **job scheduler** (like Quartz or Cron)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Run Task X at Time Y once or repeatedly.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Accuracy**: Trigger within milliseconds of the target time.
- **Durability**: If the server restarts, pending jobs must still run.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class Job { <<interface>> +execute() }
    class JobMetadata { -id, -startTime, -interval, -status }
    class Scheduler { -PriorityQueue~JobMetadata~ pQueue +schedule(job) }
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Storage**: Use a **Min-Heap (PriorityQueue)** where the "Next Execution Time" is the priority.
- **Algorithm**:
    1. Worker thread peek at top of Heap.
    2. If `time <= now`, pool and execute.
    3. Set `nextTime = now + interval`, put back in heap.
    4. If `time > now`, `sleep(time - now)`.
- **Edge cases**: **Missed Jobs**. If the server was down and a job's time passed, the scheduler should run it immediately on boot (Misfire policy).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Thread-per-job vs Thread-Pool. (Always use a Thread-Pool).
- **Architect's Strategy**: Store JobMetadata in a **Database** for durability.

---

## 87. Design an **image processing service** (LLD)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Process uploaded images (Resize, Convert format, Watermark).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Resource Intensive**: Image manipulation consumes CPU/RAM. Needs a queue to prevent server crash.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Pattern**: **Decorator Pattern** to chain operations: `Watermark(Resize(inputImage))`.
- **Pattern**: **Command Pattern** to encapsulate the task as a job.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Implementation**:
    1. Request -> `ImageJob` object.
    2. Put into a `PriorityQueue` (handle small images first?).
    3. `ImageWorker` pulls and applies transformations using a library like OpenCV or ImageMagick.
    4. Result saved to S3.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Inline vs. Background. (Always Background for anything > 2MB).
- **Production Choice**: Use **Serverless (AWS Lambda)** for image processing to pay only for the compute used.

---

## 88. Design a **service discovery client** (LLD)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Client needs to find where "PaymentService" is running.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Resilience**: If the registry goes down, use the last known "Good" IP list.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Registry Interface**: `register()`, `deRegister()`, `discover()`.
- **Cache**: Local list of healthy endpoints.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Heartbeat Logic**: A background thread in the client that sends a `PUT` to the Registry every 30 seconds to say "I'm still alive."
- **Load Balancing Algorithm**: The client chooses which instance to call using **Round Robin** or **Random**.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Client-side vs. Sidecar (Mesh). Sidecars (Istio) remove this logic from your code but add networking complexity.

---

## 89. Design a **circuit breaker** (Resilience4j style)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: If Service B is slow/down, Service A should stop calling it to avoid resource exhaustion.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Precision**: Moving window for error rates.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
stateDiagram-v2
    [*] --> Closed
    Closed --> Open : Over Error Threshold
    Open --> HalfOpen : Wait Timer Expires
    HalfOpen --> Closed : Success Rate High
    HalfOpen --> Open : Fail Rate High
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **States**: 
    - **CLOSED**: Requests flow through.
    - **OPEN**: Fail fast immediately (no network call).
    - **HALF-OPEN**: Allow 1-2 probe requests to see if B is back.
- **Pattern**: **State Pattern.**

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Precision vs Overhead.
- **Architect Advice**: Essential for **Microservices** to prevent "Cascading Failures" (One slow service bringing down the whole system).

---

## 90. Design a **cache system** (LRU / LFU)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Fast GET/SET. If full, remove Least Recently Used (LRU) element.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Efficiency**: GET and PUT must be **O(1)**.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Data Structure**: **HashMap + Doubly Linked List.**
- **HashMap**: Stores `Key -> Node`. 
- **Doubly Linked List**: Stores the order of usage. `Head` = Most Recent, `Tail` = Least Recent.

### 4. ðŸ”„ Data Flow & Implementation Details
- **PUT(K, V)**:
    1. If key exists, update value and move node to Head.
    2. If new key, add to Head.
    3. If full, delete Tail node and remove from Map.
- **GET(K)**:
    1. Find in Map.
    2. Move node to Head.
- **LFU variant**: Instead of usage time, use a `count` and multiple lists per frequency.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Thread-safety. In Java, wrap the logic in `synchronized` or use a `ReadWriteLock` for high-throughput reads.
- **Architect Choice**: Use **LinkedHashMap** in Java which has a built-in `removeEldestEntry` hook to implement LRU in 5 lines of code.

---
[⬅️ Back to Index](../../README.md)
