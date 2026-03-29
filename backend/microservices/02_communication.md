[⬅️ Back to Index](../../README.md)

# Set 10: Microservices Architecture
## Batch 93: Communication Patterns (Questions 21-40)

---

## 22. What is the difference between **synchronous** and **asynchronous** communication?

### 1. ðŸ—ï¸ High-Level Comparison
```mermaid
sequenceDiagram
    participant A as Service A
    participant B as Service B
    Note over A,B: Synchronous (REST/gRPC)
    A->>B: Request
    B-->>A: (Wait...) Response
    
    Note over A,B: Asynchronous (Kafka/RabbitMQ)
    A->>MQ: Send Message
    MQ-->>A: ACK (Immediate)
    MQ->>B: Deliver Message (Later)
```

### 2. ðŸ“ Key Differences
- **Sync**: Client blocks until response is received. High coupling (both must be up).
- **Async**: Client is free after sending. Low coupling. Better for high-throughput and long-running tasks.

---

## 25. What is **request chaining** and why is it dangerous?

### 1. ðŸ“Œ Concept
Service A calls Service B, which calls Service C, which calls Service D... to fulfill a single user request.

### 2. ðŸ—ï¸ The Danger
- **Latency**: Total latency is the sum of all hops + network overhead.
- **Availability**: If any service in the middle fails, the entire request fails. (Probability of failure increases exponentially).
- **Thread Exhaustion**: Every service in the chain is holding a thread "Busy-waiting" for the next one.

---

## 32. What is the role of Kafka in microservices?

### 1. ðŸ—ï¸ Core Responsibilities
1. **Decoupling**: Service A doesn't need to know Service B exists; it just publishes an "OrderCreated" event.
2. **Buffering**: If Service B is slow, Kafka holds the messages until it can catch up.
3. **Event Sourcing**: Storing all changes as a sequence of immutable events.
4. **Broadcast**: Multiple services (Logistics, Analytics, Email) can consume the same event independently.

---

## 35. What is **idempotency** and why is it important in microservices?

### 1. ðŸ“Œ Concept
An operation is idempotent if performing it multiple times produces the same result as performing it once.

### 2. ðŸ—ï¸ Why it Matters
In a distributed system, network timeouts are common. Service A might send a "Charge \$10" request to Payment Svc. The payment is successful, but the network drops before A gets the ACK. Service A retries.
**Result without Idempotency**: User is charged \$20 (Double Charging).

---

## 39. What is a **dead-letter queue (DLQ)** and where is it useful?

### 1. ðŸ“Œ Concept
A secondary queue where messages are sent if they cannot be processed successfully after multiple retries (e.g., due to a data format bug).

### 2. ðŸ—ï¸ Workflow
1. Consumer tries to process Message X.
2. Logic fails -> Message goes back to main queue (Retry).
3. Attempt #5 fails -> Move to **DLQ**.
4. Developer inspects DLQ, fixes the bug, and "Replays" the messages back to the main queue.

---

## 40. What is the difference between **orchestration** and **choreography**?

### 1. ðŸ—ï¸ Comparison Matrix
| Feature | **Orchestration** | **Choreography** |
| :--- | :--- | :--- |
| **Logic** | Central "Brain" (Orchestrator) tells everyone what to do. | Each service listens for events and reacts. |
| **Analogy** | A Conductor in an Orchestra. | A Dance Group where everyone follows the music. |
| **Coupling** | Moderate (Brain knows everyone). | Very Low (No one needs to know about others). |
| **Complexity** | Easy to track state. | Hard to track the "Whole Picture." |
| **Failures** | Central Point of Failure. | Harder to debug cascading effects. |

---
[⬅️ Back to Index](../../README.md)
