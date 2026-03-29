[⬅️ Back to Index](../../README.md)

# Set 6: High-Level Design (HLD)
## Batch 63: HLD Basics & Clarification (Questions 1-10)

---

## 1. What is the difference between **HLD** and **LLD**?

### 1. ðŸ“Œ Requirements & Clarification
This is the foundational question to establish an understanding of the **Design Lifecycle.** In an architect-level interview, you must distinguish between the "Big Picture" and the "Component Blueprint."
- **HLD (High-Level Design)** focuses on *system-level* interactions: Load balancers, Databases, Caches, Microservices, and and external integrations. It answers "WHAT" components exist and "HOW" they connect.
- **LLD (Low-Level Design)** focuses on *class-level* interactions: Interfaces, Design Patterns (Factory, Strategy), Database Schema (Columns/Indexes), and algorithms. It answers "HOW" a specific component works internally.

### 2. ðŸ” Scale, Constraints & Design Goals
- **HLD Goals**: Reliability, Scalability, and Availability. You worry about handling 100k requests/second.
- **LLD Goals**: Maintainability, Readability, and Extensibility. You worry about how a junior developer will add a new payment method without breaking the code (SOLID principles).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    subgraph "High Level Design (HLD)"
    LB[Load Balancer] --> AppSvc[Application Service]
    AppSvc --> DB[(Main Database)]
    AppSvc --> Redis[(Cache)]
    AppSvc --> Kafka{Message Broker}
    end

    subgraph "Low Level Design (LLD)"
    Controller --> Service
    Service --> Factory[Strategy Factory]
    Factory --> StrategyA[CreditCardStrategy]
    Factory --> StrategyB[UPIStrategy]
    Service --> Repository
    end
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **HLD Flow**: User -> DNS -> Load Balancer -> API Gateway -> Service -> DB.
- **LLD Flow**: `OrderController` receives DTO -> Maps to Entity -> Calls `OrderService` -> Service uses `DiscountCalculationStrategy` -> `OrderRepository` saves to DB.
- **Edge cases**: HLD handles **Network Partitions** (Split Brain). LLD handles **NullPointerExceptions** or **Race Conditions** in local threading.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **HLD Trade-off**: Choosing between Consistency and Availability (CAP Theorem).
- **LLD Trade-off**: Choosing between "Composition" and "Inheritance." 
**Common Mistake**: Trying to explain database sharding (HLD) during a question about the Singleton Pattern (LLD). Keep the boundaries clear.

---

## 2. What are the main things you should clarify before starting a system design interview?

### 1. ðŸ“Œ Requirements & Clarification
Clarification is the most important step for a Senior Architect. Never start drawing without defining the **Bounded Context.**
- **Functional**: Who is useing the system? What are the core actions (e.g., "Post a tweet," "Follow a user")?
- **Non-Functional**: Does it need to be real-time? How many users? What is the read/write ratio?

### 2. ðŸ” Scale, Constraints & Design Goals
- **DAU/MAU**: Daily/Monthly Active Users. (e.g., 100 Million DAU).
- **Requests Per Second (RPS)**: Write RPS vs Read RPS.
- **Storage**: Total data over 5 years. (e.g., 10 PB).
- **Latency**: P99 response time expected (e.g., < 200ms).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
A Senior Architect uses a **Back-of-the-envelope** calculation chart:
| Metric | Value |
| :--- | :--- |
| **Reads** | 10,000 / sec |
| **Writes** | 1,000 / sec |
| **Payload Size** | 1 KB |
| **Bandwidth** | 10 MB/sec incoming |

### 4. ðŸ”„ Data Flow & Implementation Details
- Ask about **Consistency**: Is it okay if a user sees a tweet 2 seconds late (Eventual Consistency)?
- Ask about **Global vs Local**: Do we have users in different continents?
- **Edge cases**: What happens if the service is down? Do we show a stale cache or an error page?

### 5. âš–ï¸ Trade-offs & Production Considerations
The "Architectural Trap": Moving too fast into "Microservices" for a system that only has 10 users.
**Trade-off**: Simplicity vs. Scalability. Always start with the simplest design and scale it up only when the constraints (defined in this section) demand it.

---

## 3. What are **functional requirements** and **non-functional requirements**?

### 1. ðŸ“Œ Requirements & Clarification
- **Functional Requirements (FRs)**: Define **WHAT** the system does. These are the features. (e.g., "A user can upload a video").
- **Non-Functional Requirements (NFRs)**: Define **HOW well** the system performs. These are the "Ability" traits (Scalability, Availability, Reliability, Maintainability).

### 2. ðŸ” Scale, Constraints & Design Goals
In an interview, FRs determine the **API Design**, and NFRs determine the **Infrastructure Selection.**
- **FR Example**: "User can send messages." -> Needs `POST /v1/messages`.
- **NFR Example**: "Message delivery must be under 100ms." -> Needs `WebSockets` + `Redis Pub/Sub`.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    FR[Functional: Features] --> Logic[Business Logic]
    NFR[Non-Functional: -ilities] --> Platform[Infrastructure & Architecture]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Handling NFR Failures**: If the NFR is "Availability," we implement **Redundancy** (Multi-AZ).
- **Handling FR Failures**: If the FR is "Payment," we implement **Idempotency** and **Retries.**
- **Edge cases**: When high availability conflicts with consistency (CAP Theorem).

### 5. âš–ï¸ Trade-offs & Production Considerations
**Mistake**: Treating NFRs as an afterthought.
**Trade-off**: "Security" (an NFR) often adds "Latency" (another NFR). Encrypting every single database field will protect data but slow down every query. A Senior Architect makes this trade-off explicitly.

---

## 4. What are common non-functional requirements in backend systems?

### 1. ðŸ“Œ Requirements & Clarification
NFRs represent the **Quality Attributes.** They are the "System Constraints" that keep the application healthy under pressure.
Common NFRs: **Availability, Scalability, Reliability, Security, Durability, Observability, and Low Latency.**

### 2. ðŸ” Scale, Constraints & Design Goals
- **Availability**: The "Uptime" (e.g., 99.99% - "Four Nines").
- **Reliability**: Does the system perform correctly every time without errors?
- **Durability**: Once data is saved, it is never lost (Critical for Banks).
- **Scalability**: Can the system handle 10x more load with 10x more resources?

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Architectural patterns for NFRs:
- **Availability** -> Health Checks + Auto-scaling.
- **Security** -> OAuth2 + TLS 1.3 + SQL Injection guards.
- **Latency** -> CDNs + Local Caching + Async processing.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Data Flow**: To ensure **Durability**, data must be flushed to disk or replicated to 3 nodes before acknowledging the write.
- **Edge cases**: "The Thundering Herd" problem when a cache expires and thousands of requests hit the NFR-constrained DB simultaneously.
- **Scaling**: Using **Rate Limiters** to protect NFRs during traffic spikes.

### 5. âš–ï¸ Trade-offs & Production Considerations
**Trade-off**: "High Availability" often requires "Multi-region replication," which introduces "Network Latency." 
**Mistake**: Asking for "High Consistency" and "High Availability" at the same time for a global system (Impossible per CAP theorem).

---

## 5. What does **scalability** mean in system design?

### 1. ðŸ“Œ Requirements & Clarification
Scalability is the ability of a system to handle **Increased Load** by adding **Proportional Resources.** It is not "Performance" (which is speed); it is "Throughput" (which is capacity).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Vertical Scalability**: Adding more power (CPU/RAM) to a single machine.
- **Horizontal Scalability**: Adding more machines to the cluster.
- **Elasticity**: The ability to scale up AND down automatically based on real-time traffic.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    Traffic[Incoming Load] --> LB[Load Balancer]
    subgraph "Scalable Cluster"
    S1[Service Node 1]
    S2[Service Node 2]
    S3[Service Node 3]
    end
    LB --> S1
    LB --> S2
    LB --> S3
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Statelessness**: To scale horizontally, services must be **Stateless.** If Node 1 stores a user session in RAM, Node 2 cannot handle the next request.
- **Data Flow**: Using **Shared Session Storage** (Redis) or **JWTs** allows any node to handle any request.
- **Edge cases**: The **Database Bottleneck**. You can scale your app nodes to 1000, but if they all hit one SQL server, your system will crash. (Solution: Sharding).

### 5. âš–ï¸ Trade-offs & Production Considerations
**Trade-off**: Horizontal scaling adds **Complexity.** You now have to deal with service discovery, distributed tracing, and network failures. 
**Mistake**: Thinking a system is "Scalable" just because it is in the Cloud. You must design for it.

---

## 6. What is the difference between **horizontal scaling** and **vertical scaling**?

### 1. ðŸ“Œ Requirements & Clarification
- **Vertical (Scaling UP)**: Upgrading the CPU/RAM of the existing server. 
- **Horizontal (Scaling OUT)**: Adding more instances of the same server.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Vertical Limits**: Machines have a hard physical limit (e.g., 256GB RAM). Once you hit that, you cannot grow further.
- **Horizontal Limits**: Theoretically infinite, provided the architecture supports it.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
| Feature | Vertical | Horizontal |
| :--- | :--- | :--- |
| **Simplicity** | High (No network complexity) | Low (Needs Load Balancer) |
| **SPOF** | Yes (Single Point of Failure) | No (Resilient) |
| **Cost** | Becomes exponentially expensive | Linear cost |
| **Downtime** | Usually requires a restart | zero downtime (rolling updates) |

### 4. ðŸ”„ Data Flow & Implementation Details
- **Vertical Flow**: All threads access the same shared memory.
- **Horizontal Flow**: Distributed nodes communicate via network JSON/Protobuf.
- **Edge cases**: **Sticky Sessions.** In horizontal scaling, if you use standard sessions, you need "Session Affinity" to ensure a user stays on the same server, which produces unbalanced load. Use external Redis instead.

### 5. âš–ï¸ Trade-offs & Production Considerations
**Strategic Decision**: Start with Vertical scaling for development and small-scale apps (e.g., a simple internal tool). Switch to Horizontal for production microservices.
**Common Mistake**: Trying to horizontally scale a legacy "Monolithic Database" that doesn't support replication.

---

## 7. What is **availability** and why is it important?

### 1. ðŸ“Œ Requirements & Clarification
Availability is the percentage of time that a system is **Operational and Accessible** to the user. It is measured in "Nines." 99.9% (3 nines) = 8.7 hours of downtime per year.

### 2. ðŸ” Scale, Constraints & Design Goals
- **High Availability (HA)**: Ensuring that the system stays up even if some components fail.
- **Target**: 99.99% or 99.999% for critical systems like Payment Gateways.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    User --> GSLB[Global DNS / Load Balancer]
    subgraph "Region A"
    RA[App Nodes] --> DBA[(DB Primary)]
    end
    subgraph "Region B"
    RB[App Nodes] --> DBB[(DB Replica)]
    end
    GSLB --> RegionA
    GSLB --> RegionB
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Failover Logic**: If Region A fails, the GSLB detects it via a **Health Check** and routes 100% of traffic to Region B.
- **Redundancy**: Having multiple "Keep-alive" nodes.
- **Edge cases**: **Cascading Failures.** If Node 1 fails, Node 2 takes its load. If Node 2 is under-provisioned, it also crashes, leading to a total system blackout. (Solution: Circuit Breakers).

### 5. âš–ï¸ Trade-offs & Production Considerations
**Trade-off**: Availability vs. Cost. Running a "Hot-Standby" (a second server doing nothing but waiting) is expensive but ensures zero downtime.
**Mistake**: Not testing your "Failover" mechanism. If you don't test it, it probably won't work when the real disaster happens.

---

## 8. What is **fault tolerance** in distributed systems?

### 1. ðŸ“Œ Requirements & Clarification
Fault tolerance is the system's ability to **Continue Operating** properly in the event of the failure of one or more of its components. It is not just about "staying up" (Availability), but about "behaving correctly" under stress.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Mean Time To Failure (MTTF)**: How long a component lasts.
- **Mean Time To Repair (MTTR)**: How fast we fix it.
- **Resilience**: The ability to "Bounce back" from a fault.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Architectural patterns for Fault Tolerance:
- **Replication**: Storing data on 3 nodes (2 can fail, 1 survives).
- **Checkpointing**: Saving state periodically so we can restart from a known point.
- **Bulkheading**: Isolating components so a failure in "Email Service" doesn't crash the "Checkout Service."

### 4. ðŸ”„ Data Flow & Implementation Details
- **Data Flow**: Using **Idempotent Retries.** If the network fails mid-request, the client retries. The server detects the retry and doesn't charge the user twice.
- **Edge cases**: **The Byzantine Fault.** A node doesn't just crash; it starts sending *incorrect/garbage* data. (Solution: Consensus algorithms like Paxos/Raft).

### 5. âš–ï¸ Trade-offs & Production Considerations
**Trade-off**: Performance vs. Reliability. Writing data to 3 nodes is slower than 1, but it survives a disk fire.
**Mistake**: Confusing Fault Tolerance with Disaster Recovery (DR). DR is about "Backups"; Fault Tolerance is about "Live Redundancy."

---

## 9. What is the difference between **latency** and **throughput**?

### 1. ðŸ“Œ Requirements & Clarification
- **Latency**: The **Time** taken for a single request to travel from source to destination (and back). (e.g., 50ms).
- **Throughput**: The **Quantity** of requests/data processed per unit of time. (e.g., 5000 requests/sec).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Analogy**: A pipe carrying water. 
    - **Latency** is the time it takes for one drop to reach the end. 
    - **Throughput** is how many gallons per minute exit the pipe.
- **Business Goal**: Low Latency (Happy users) and High Throughput (Efficient infra).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Optimizing for each:
- **Low Latency**: Use Caching, CDN, Edge Computing, and faster CPUs.
- **High Throughput**: Use Parallel Processing, Batching, and Horizontal Scaling.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Data Flow**: To improve **Throughput**, we use **Queueing.** We accept 1000 orders/sec into Kafka (High Throughput) but process them one by one (Higher Latency for fulfillment).
- **Edge cases**: **The Wait-Time Paradox.** If your system hits 90% utilization, Throughput hits its peak, but Latency becomes "Infinite" because every new request has to wait in a massive queue.

### 5. âš–ï¸ Trade-offs & Production Considerations
**Trade-off**: "Batching" increases Throughput (better efficiency) but also increases Latency (the first item in the batch has to wait for the last one).
**Mistake**: Measuring only "Average Latency." Always measure **Tail Latency** (P95, P99) to find the users who are having a terrible experience.

---

## 10. What are the common building blocks of a backend system?

### 1. ðŸ“Œ Requirements & Clarification
Every HLD problem can be solved by combining a few standard **Infrastructure Building Blocks.** A Senior Architect should know exactly what each one solves.

### 2. ðŸ” Scale, Constraints & Design Goals
- **DNS**: Maps names to IPs.
- **Load Balancer**: Distributes traffic.
- **API Gateway**: Auth, Rate-limiting, Routing.
- **Cache (Redis/Memcached)**: Speeds up reads.
- **Message Queue (Kafka/RabbitMQ)**: Decouples services.
- **Database (SQL/NoSQL)**: Persistent storage.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    User --> DNS[DNS]
    DNS --> LB[Load Balancer]
    LB --> Gateway[API Gateway]
    Gateway --> ServiceA[Microservice A]
    ServiceA --> Cache[(Redis Cache)]
    ServiceA --> DB[(Primary DB)]
    ServiceA --> MQ{Message Queue}
    MQ --> ServiceB[Microservice B]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Request Flow**: Gateway validates JWT -> Checks Redis for cached data -> If missing, query SQL -> Update Redis -> Return to user.
- **Async Flow**: Service A sends event to MQ -> Service B consumes and updates Dashboard/Elasticsearch.
- **Edge cases**: **Cache Stampede**. When the fundamental building blocks overlap (e.g., using Redis as a database).

### 5. âš–ï¸ Trade-offs & Production Considerations
**The "Simplicity" Rule**: Every building block you add increases **Operational Complexity.** Don't add a Kafka if a simple HTTP call or a Postgres table will work.
**Mistake**: Over-engineering. Starting with 10 building blocks for a prototype that only needs a Monolith + Postgres.

---
[⬅️ Back to Index](../../README.md)
