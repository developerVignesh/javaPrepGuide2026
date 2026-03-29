[⬅️ Back to Index](../../README.md)

# Set 6: High-Level Design (HLD)
## Batch 67: Production Trade-offs & Decisions (Questions 41-50)

---

## 41. How do you decide whether to use **monolith** or **microservices**?

### 1. ðŸ“Œ Requirements & Clarification
- **Monolith**: A single application where all features (User, Order, Payment) are built together in one codebase and deployed as one unit.
- **Microservices**: Decomposing functionality into independent, small services that communicate over the network.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Scale**: Monoliths scale well for 90% of apps. Microservices are for "Google-scale" or "Netflix-scale" teams.
- **Complexity**: Monoliths are simple to develop/deploy. Microservices introduce massive operational overhead.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    subgraph "Monolith"
    M[One App: User+Order+Pay] --> DB[(One DB)]
    end
    subgraph "Microservices"
    U[User Svc] --> UDB[(User DB)]
    O[Order Svc] --> ODB[(Order DB)]
    P[Pay Svc] --> PDB[(Pay DB)]
    end
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Decision Matrix**:
    - **Team Size**: If you have 5 developers, use **Monolith**. If you have 50-100+ developers in different timezones, use **Microservices**.
    - **Deployment**: If one module (e.g., Image Processing) needs different hardware/scaling than the rest, use **Microservices**.
    - **Boundaries**: If your business domains are clear (DDD), microservices work better.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **The "Distributed Monolith"**: The biggest risk. If Service A cannot run without Service B being up, you have the downsides of both architectures.
- **Trade-off**: Simplicity vs. Agility.
- **Architect's Strategy**: **Monolith First.** Start with a modular monolith. Only break out into microservices when you hit a specific scaling or team-bottleneck.

---

## 42. How do you decide between **SQL** and **NoSQL** in system design?

### 1. ðŸ“Œ Requirements & Clarification
- **SQL (Relational)**: Structured data, fixed schema, complex joins, ACID compliance.
- **NoSQL (Non-Relational)**: Unstructured data, dynamic schema, high scalability, BASE (Basic Availability, Soft state, Eventual consistency).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Vertical Scaling**: SQL typically scales up (more CPU).
- **Horizontal Scaling**: NoSQL is built to scale out (sharding across thousands of nodes).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
| Goal | SQL (Postgres/MySQL) | NoSQL (Mongo/Cassandra) |
| :--- | :--- | :--- |
| **Data Integrity** | High (Financials) | Low/Medium (Social feeds) |
| **Flexibility** | Rigid Schema | Schema-less (JSON) |
| **Reads** | Complex Joins | Key-Value / Simple queries |
| **Consistency** | Strong Partitioning | Eventual Consistency |

### 4. ðŸ”„ Data Flow & Implementation Details
- **When to use SQL**: Banking, Order management, ERP, any app where **data relationships** are fixed and transactions are critical.
- **When to use NoSQL**: Real-time analytics, Chat messages, IoT data, Product Catalogs with flexible attributes.
- **Edge cases**: **Polyglot Persistence**. Use SQL for user accounts and NoSQL for user activity logs in the same system.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **The Joins Problem**: NoSQL does not support Joins. You must aggregate (denormalize) data yourself in code.
- **Trade-off**: "Development Speed" (NoSQL) vs "Data Quality" (SQL).
- **Architect's View**: SQL is the "Safe Default." Only move to NoSQL if you have a specific requirement for high write throughput or massive horizontal scaling that SQL cannot meet.

---

## 43. When should Redis be used in architecture?

### 1. ðŸ“Œ Requirements & Clarification
Redis is an **In-memory Data Structure Store** used as a Database, Cache, and Message Broker. It is extremely fast (sub-millisecond latency).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Throughput**: Supporting 100k+ operations per second on a single machine.
- **Durability**: Redis can persist data (RDB/AOF), but it is primarily a "Volatile" store.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Common Patterns:
- **Cache-Aside**: Storing results of slow DB queries.
- **Session Store**: Shared state for stateless microservices.
- **Rate Limiter**: Using `INCR` and `EXPIRE`.
- **Leaderboard**: Using `Sorted Sets` (ZSET).
- **Pub/Sub**: Real-time lightweight messaging.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Data Structures**: Lists (Queues), Sets (Unique tags), Hashes (Objects), Strings (Values).
- **Flow**: App asks Redis -> If Hit, return -> If Miss, query DB and update Redis.
- **Edge cases**: **Full RAM Failure**. If Redis memory is full, it will start evicting old keys (LRU/LFU policy).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Volatility vs Speed. If the server crashes, data in RAM is gone (mostly).
- **Production Choice**: Use **Redis Sentinel** (High Availability) or **Redis Cluster** (Scalability) for production environments to ensure your cache doesn't become a single point of failure.

---

## 44. When should Kafka be used in a system?

### 1. ðŸ“Œ Requirements & Clarification
Apache Kafka is a **Distributed Streaming Platform** designed for high-throughput, fault-tolerant, and real-time data integration.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Scale**: Billions of events per day.
- **Durability**: Messages are persisted to disk and replicated.
- **Consistency**: Order is guaranteed within a partition.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Use Kafka when:
- You need a **Buffer** for high-volume logs (Log Aggregation).
- You have **Multiple Consumers** for the same event (Pub/Sub).
- You need **Event Sourcing** (Keep track of every state change).
- You are building **Real-time Analytics** (Flink/Spark Streaming).

### 4. ðŸ”„ Data Flow & Implementation Details
- **Architecture**: Topic -> Partitions -> Nodes. Producers append; Consumers track "Offset."
- **Data Flow**: Web App -> Kafka -> [Analytics Service, Search Indexer, Archival S3].
- **Edge cases**: **Rebalancing**. When a consumer joins or leaves, Kafka redistributes partitions, which can cause temporary lag.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Operational Complexity. Kafka is hard to manage (Zookeeper, JVM tuning).
- **Architect Strategy**: Use Kafka for **The Backbone** of your data ecosystem. If you just need a simple "Task Queue" for one service, use RabbitMQ or SQS instead.

---

## 45. When should RabbitMQ or SQS be used instead of Kafka?

### 1. ðŸ“Œ Requirements & Clarification
These are **Message Queues** (MQ), whereas Kafka is a **Message Stream**.
- **RabbitMQ**: Smart broker, complex routing (headers, regex), pushed-based.
- **SQS**: Managed AWS service, zero maintenance, scales automatically.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Throughput**: Kafka is higher. RabbitMQ/SQS are sufficient for millions of messages a day.
- **Logic**: RabbitMQ is better at **Targeted Routing.**

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
| Feature | Kafka | RabbitMQ | AWS SQS |
| :--- | :--- | :--- | :--- |
| **Cleanup** | Messages retained | Deleted after consumption | Deleted after consumption |
| **Logic** | Dumb Broker / Smart Consumer | Smart Broker / Dumb Consumer | Serverless / Managed |
| **Scaling** | Manual Partitioning | Horizontal Scaling | Automatic (Cloud) |
| **Best For** | Streams, Analytics, Logs | Task Queues, Order Flows | Fast Cloud Integration |

### 4. ðŸ”„ Data Flow & Implementation Details
- **Sync/Async**: These are all Asynchronous. 
- **Ack Mechanism**: In RabbitMQ, if a consumer doesn't "ACK," the message stays in the queue. In Kafka, the consumer just increments its offset pointer.
- **Edge cases**: **Dead Letter Queue (DLQ)**. Both RabbitMQ and SQS have built-in support for moving "un-processable" messages to a separate bucket easily.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **The "Managed" Trade-off**: SQS is great because you don't manage any servers. But you are "Vendor Locked" to AWS.
- **Architect's Logic**: Choose **RabbitMQ** for complex enterprise messaging, **SQS** for rapid cloud development, and **Kafka** for big data streams.

---

## 46. How do you handle **idempotency** in distributed systems?

### 1. ðŸ“Œ Requirements & Clarification
Idempotency means that performing the same operation multiple times has the **Same Result** as performing it once. 
Example: A user clicks "Order" twice due to lag. The system must only charge them once.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Network Failure**: A request can time out even if the server processed it. The client will retry.
- **Goal**: Safety and Data Integrity.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    Client -->|Req + Request-ID| Server
    Server -->|Check ID| Redis[(Idempotency Key Store)]
    Redis -->|Exists| Return[Return Previous Response]
    Redis -->|New| Process[Process & Save Result]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Implementation**:
    1. Client generates a **UUID** (request identifier).
    2. Server receives request. Checks `Request-ID` in Redis or DB.
    3. If found, return cached response.
    4. If not found, process the request inside a **Transaction (SQL)**.
    5. Save the result and the ID to the DB/Redis.
- **Edge cases**: **Race Conditions.** If two retries hit simultaneously, use a **Distributed Lock** on the ID.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Storage Trade-off**: You must store these IDs for a "Retention Period" (e.g., 24 hours), which costs memory.
- **Production Choice**: Use **DB Unique Constraints** as the final "Safety Net" against duplicate inserts.

---

## 47. How do you handle **retry** safely in production systems?

### 1. ðŸ“Œ Requirements & Clarification
Retrying is the act of re-attempting a failed operation. If done incorrectly, it can cause the "Retry Storm" (DDoS-ing your own service).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Recover from "Transient Errors" (Network flicker, DB restart).
- **Prevention**: Stop retrying if the error is permanent (401 Unauthorized, 400 Bad Request).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Components of a Safe Retry:
- **Exponential Backoff**: Increasing the wait time between retries (1s, 2s, 4s, 8s).
- **Jitter**: Adding a random delay (e.g., 2.1s instead of 2.0s) so multiple clients don't retry at the exact same millisecond.
- **Max Retries**: Stop after N attempts.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: Call Service -> Fail -> Wait (Backoff + Jitter) -> Call Service again.
- **Circuit Breaker Integration**: If the error rate stays high, **Trip the Circuit** and stop retrying for 30 seconds.
- **Edge cases**: **Non-idempotent endpoints.** Never retry a "Payment" call without an Idempotency Key (Batch 46).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Latency vs. Success Rate. More retries mean the user waits longer before seeing an error.
- **Architect Choice**: Use **Resilience4j** (Java) to implement this logic with zero boiler-plate code.

---

## 48. How do you avoid **single points of failure** (SPOF) in architecture?

### 1. ðŸ“Œ Requirements & Clarification
An SPOF is any part of the system that, if it fails, stops the **Entire System** from working.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: "Anti-Fragility."
- **Redundancy**: Having "n + 1" instances for every critical component.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Scanning for SPOF:
- **Load Balancer**: Use high-availability pairs.
- **Application**: Use 3+ nodes in different Availability Zones (AZs).
- **Database**: Use Primary-Secondary replication with automatic failover.
- **Cache**: Use Redis Cluster with replicas.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Multi-Region**: Even better. If an entire AWS data center (Region) goes offline, traffic routes to another.
- **Flow**: DNS detects region failure -> routes to backup IP.
- **Edge cases**: **Shared DNS.** If your DNS provider (like Route53) is down, it's a global SPOF.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Cost vs. Reliability. Running 3 nodes instead of 1 costs 3x more.
- **Trade-off**: Complexity. Managing "Failover" is extremely hard to get right manually.
- **Architect's Strategy**: Use **Chaos Engineering** (Netflix Chaos Monkey) to intentionally kill nodes in production and prove your architecture is SPOF-free.

---

## 49. How do you design systems for **observability**?

### 1. ðŸ“Œ Requirements & Clarification
Observability is the ability to understand the **Internal State** of a system based on its **External Outputs** (Telemetry data). It is more than just "Monitoring."

### 2. ðŸ” Scale, Constraints & Design Goals
- **The Three Pillars**: **Metrics, Logs, and Traces.**
- **Goal**: Fast incident detection (MTTD) and resolution (MTTR).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    App[App Nodes] -->|Push| Prom[Prometheus: Metrics]
    App -->|Stream| Kafka[Kafka: Logs]
    App -->|Propagate| Jaeger[Jaeger/Zipkin: Tracing]
    Prom --> Grafana[Grafana Dashboard]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Distributed Tracing**: Each request gets a `trace_id`. It is passed in headers from Gateway -> Svc A -> Svc B. You can see the "Gantt Chart" of the request.
- **Metrics**: Count of 200/500 errors, RAM usage, Latency P99.
- **Structured Logs**: Logging in JSON format so Elasticsearch can filter by `customer_id` instantly.
- **Edge cases**: **Cardinality Explosion**. Storing too many custom metrics (e.g., a metric for every single user ID) will crash your Prometheus server.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Performance overhead. Tracing and heavy logging can slow down the app. (Solution: Samplingâ€”only trace 1% of requests).
- **Architect Strategy**: **"Dashboards are for normal times; Logs are for investigations; Traces are for performance bottlenecks."**

---

## 50. What are the most common mistakes candidates make in HLD interviews?

### 1. ðŸ“Œ Requirements & Clarification
High-Level Design interviews are not just about "Tools"; they are about **Structured Thinking and Trade-off Analysis.**

### 2. ðŸ” Scale, Constraints & Design Goals
The #1 mistake is **Diving into the solution without clarifying requirements.**
- **Constraint**: Thinking "Microservices" is the answer to everything.
- **Constraint**: Over-engineering for a small user base.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Common Anti-patterns:
- **Vague Components**: Drawing a box labeled "Server" without explaining what it does.
- **Missing Data Storage**: Not specifying if they use SQL, NoSQL, or Object Storage.
- **Ignoring Scale**: Saying "I will use a SQL database" for a system that needs to store 10 Petabytes of logs.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Mistake**: Not handling failure. Assuming every network call and DB query succeeds.
- **Mistake**: Not knowing the **Back-of-the-envelope** numbers (e.g., how much data fits on a disk?).
- **Mistake**: Not mentioning **Monitoring/Security**.

### 5. âš–ï¸ Trade-offs & Production Considerations
**The Fatal Flaw**: Not being able to justify **WHY** a technology was chosen. 
"Why use Kafka?" 
- *Bad Answer*: "It's fast and popular." 
- *Senior Architect Answer*: "Because we have multiple independent consumers for user events and we need the durability and log-retention it provides compared to RabbitMQ." 
Always lead with the **Trade-off.**

---
[⬅️ Back to Index](../../README.md)
