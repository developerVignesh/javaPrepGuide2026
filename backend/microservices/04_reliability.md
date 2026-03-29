[⬅️ Back to Index](../../README.md)

# Set 10: Microservices Architecture
## Batch 95: Reliability & Resilience (Questions 56-75)

---

## 57. What is a circuit breaker?

### 1. ðŸ“Œ Concept
A safety mechanism that prevents an application from repeatedly trying to execute an operation that's likely to fail, allowing it to "Fail Fast" and recover.

### 2. ðŸ—ï¸ State Machine Diagram
```mermaid
stateDiagram-v2
    [*] --> Closed: Normal Operation
    Closed --> Open: Failure Threshold Reached
    Open --> HalfOpen: Wait Duration Over
    HalfOpen --> Open: Single Failure
    HalfOpen --> Closed: Success Threshold Reached
```

### 3. ðŸ” Role
- **Closed**: Requests flow normally.
- **Open**: Requests fail immediately without calling the target. (Bulkhead effect).
- **Half-Open**: Trial requests are sent to see if the service recovered.

---

## 63. What is bulkhead pattern?

### 1. ðŸ“Œ Concept
Inspired by ship design. If one compartment (Service A) is flooded, the entire ship (The App) doesn't sink because the bulkhead prevents water from reaching other compartments.

### 2. ðŸ—ï¸ Implementation
- **Thread Pool Bulkheads**: Give each service its own dedicated thread pool. If Service B hangs, it only fills its own pool, leaving Service A's pool free for other work.

---

## 70. What is Saga pattern?

### 1. ðŸ“Œ Concept
A sequence of local transactions where each service performs a local update and publishes an event/message to trigger the next service. **Consistency is eventually reached.**

### 2. ðŸ—ï¸ Orchestration vs Choreography Diagram
```mermaid
graph LR
    subgraph "Choreography (Event-Based)"
    S1[Order] -->|Created| S2[Payment]
    S2 -->|Paid| S3[Inventory]
    S2 -->|Failed| S1[Cancel Order]
    end

    subgraph "Orchestration (Central Brain)"
    Brain[Order Manager] -->|Pay| P[Payment]
    P -->|ACK| Brain
    Brain -->|Reserve| I[Inventory]
    end
```

---

## 73. Why is 2-phase commit (2PC) usually avoided in microservices?

### 1. âš–ï¸ Senior Decision
1. **The "Blocker" Problem**: 2PC is a blocking protocol. All resources are locked until the coordinator commits. High latency.
2. **The "Coordinator" Problem**: If the coordinator fails, resources can be locked indefinitely.
3. **The "Partition" Problem**: In a distributed system (CAP), it is impossible to guarantee 2PC across network partitions reliably.
4. **Conclusion**: Saga is preferred as it is asynchronous and scales better.

---

## 74. How do you handle compensating transactions?

### 1. ðŸ“Œ Concept
A transaction that "Undoes" the effects of a previous successful local transaction in a Saga if a subsequent step fails.

### 2. ðŸ”„ Example Workflow
1. **Step 1**: Order Service reserves an item (Success).
2. **Step 2**: Payment Service fails (Insufficient Funds).
3. **Compensating Action**: Order Service MUST receive a "PaymentFailed" event and **Release the reserved item**.
4. **Crucial**: The compensating transaction itself must be **Idempotent**.

---
[⬅️ Back to Index](../../README.md)
