[⬅️ Back to Index](../../README.md)

# Set 6: High-Level Design (HLD)
## Batch 64: Core Architecture & Scaling (Questions 11-20)

---

## 11. What is a **load balancer** and why is it used?

### 1. ðŸ“Œ Requirements & Clarification
A **Load Balancer (LB)** is a networking device or software that distributes incoming network traffic across multiple servers. Its primary goal is to ensure that no single server bears too much load, thereby improving the **Availability** and **Reliability** of the application.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Load Distribution**: Spreading 1 million requests across 10 servers.
- **High Availability**: If Server A dies, traffic is rerouted to Server B.
- **Throughput**: Supporting increasing traffic by simply adding more servers behind the LB.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    Client[Internet Clients] --> LB{Load Balancer}
    subgraph "Server Pool"
    S1[App Server 1]
    S2[App Server 2]
    S3[App Server 3]
    end
    LB -- Health Check --> S1
    LB --> S1
    LB --> S2
    LB --> S3
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Algorithms**: 
    - **Round Robin**: Sequential distribution.
    - **Least Connections**: Sends to the server with the fewest active sessions.
    - **IP Hash**: Maps client IP to a specific server (useful for sticky sessions).
- **Health Checks**: The LB periodically pings servers. If a server doesn't respond with a 200 OK, it is marked "OUT" and traffic stops flowing to it until it recovers.
- **Layer 4 vs Layer 7**: 
    - L4 (Transport): Fast, based on IP/Port.
    - L7 (Application): Smarter, based on URL path, Headers, or Cookies.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: The LB itself can become a **Single Point of Failure (SPOF)**. (Solution: Use Active-Passive LB pairs with a floating VIP).
- **Complexity**: Hardware LBs (F5) are expensive; Software LBs (NGINX, HAProxy) are flexible but require maintenance.
- **SSL Termination**: Offloading SSL/TLS decryption to the LB saves CPU cycles on the app servers.

---

## 12. What is the difference between **stateless** and **stateful** services?

### 1. ðŸ“Œ Requirements & Clarification
- **Stateless**: The server does not store any client data between requests. Each request contains ALL the information needed to process it (e.g., a JWT token).
- **Stateful**: The server remembers client data (session) from previous interactions. Subsequent requests depend on the stored state on that specific server.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Scalability**: Stateless services are infinitely easier to scale.
- **Consistency**: Stateful services make it harder to ensure consistency across multiple instances.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    User --> LB{LB}
    subgraph "Stateless"
    S1[Node 1] -- Gets Auth from --> Redis[(Shared Redis)]
    S2[Node 2] -- Gets Auth from --> Redis
    end
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Stateless Flow**: Client sends request with ID + Token -> Node 2 receives -> Node 2 validates token via DB/Redis -> Node 2 returns response. It doesn't matter which node handles it.
- **Stateful Flow**: Client logs into Node 1 -> Node 1 saves `user_id` in RAM -> Next request hits Node 2 -> Node 2 says "Who are you?" because it has no record of the session.
- **Edge cases**: **Sticky Sessions** are a patch for stateful services, but they break if a node crashes, as the state is lost forever.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Statelessness requires an external, highly available store (Redis/DB) for state, which adds a network hop.
- **Architect's Choice**: Always aim for **Stateless App Servers** and keep the state in the **Data Tier** (DB/Cache). This allows for easy auto-scaling and blue-green deployments.

---

## 13. Why are stateless services preferred in microservices architecture?

### 1. ðŸ“Œ Requirements & Clarification
Microservices are designed for **Agility** and **Scale.** Storing state inside a service creates "Gravity" that makes it hard to move, restart, or replicate the service.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Seamless auto-scaling (up/down).
- **Goal**: Fault tolerance (any node can die without affecting the user).
- **Goal**: Deployment flexibility (restart nodes one-by-one).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
In a stateless architecture:
- **Compute** is separated from **State.**
- Instances are "Cattle, not Pets"â€”disposable and identical.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Request Flow**: User info is passed as **Context** (metadata) in the request.
- **Horizontal Scaling**: To handle 2x traffic, you spin up 2x clones. Since they have no internal state, they are ready to serve immediately.
- **Edge cases**: When a service *must* be stateful (e.g., a real-time game server or a database), we use **StatefulSets** in Kubernetes, which provide stable identities and persistent storage.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Passing state in every request (e.g., large JWTs) increases **Payload Size.**
- **Benefit**: Simpler Load Balancing. You don't need "Layer 7 Session Affinity"; any Round-Robin algorithm works perfectly.
- **Senior View**: Statelessness is the bedrock of **Cloud-Native** architecture. It enables "Self-healing" systems.

---

## 14. What is **caching** and where can it be used?

### 1. ðŸ“Œ Requirements & Clarification
Caching is the process of storing copies of data in a **High-Speed Storage Layer** (usually RAM) to serve future requests faster. It avoids expensive computations or slow database disk I/O.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Latency**: Reducing 200ms DB queries to 2ms RAM lookups.
- **Throughput**: Reducing the load on the primary DB so it can handle more write traffic.
- **Cost**: RAM is expensive; use caching only for "Hot Data."

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    App -->|Check| Cache[(Redis)]
    Cache -->|Miss| DB[(Postgres)]
    DB -->|Update| Cache
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Where to cache**:
    - **Client-side**: Local storage / Browser cache.
    - **CDN**: Near the user for static assets (Images/JS).
    - **API Gateway**: Caching entire HTTP responses.
    - **Application**: In-memory (Caffeine) or Distributed (Redis).
    - **Database**: Buffer pools and result caches.
- **Strategies**:
    - **Cache Aside**: App checks cache, then DB, then updates cache. (Most common).
    - **Read Through**: App talks only to Cache; Cache fetches from DB if missing.
    - **Write Through**: Save to Cache AND DB simultaneously.
    - **Write Behind**: Save to Cache, asynchronously update DB later. (High performance, risk of data loss).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **The #1 Problem**: **Cache Invalidation.** "There are two hard things in Computer Science: cache invalidation and naming things."
- **Trade-off**: Freshness vs. Speed. If you cache for an hour, the user might see old prices.
- **Mistake**: Not setting a **TTL (Time To Live).** A cache without TTL is just a second, disorganized database.

---

## 15. What is the difference between **database cache**, **application cache**, and **CDN cache**?

### 1. ðŸ“Œ Requirements & Clarification
These differ in **Where** they sit in the request pipeline and **What** they store.
- **CDN Cache**: Stores static files at the "Edge" (near user location).
- **Application Cache**: Stores objects/results inside or near the code.
- **Database Cache**: Stores disk blocks or query results inside the DB engine.

### 2. ðŸ” Scale, Constraints & Design Goals
- **CDN**: Goal = Reduce Network Latency (Internet speed).
- **App Cache**: Goal = Reduce Computational Latency (Code speed).
- **DB Cache**: Goal = Reduce Disk I/O Latency (Hardware speed).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
| Cache Type | Location | Managed By | Stores |
| :--- | :--- | :--- | :--- |
| **CDN** | Global Edge (Cloudflare/Akamai) | ISP/Cloud Provider | HTML, CSS, JS, Images |
| **App** | Redis / In-App (Ehcache) | Developer | Java Objects, Auth sessions |
| **DB** | DB Server RAM | DB Engine (Oracle/MySQL) | Data pages, Query plans |

### 4. ðŸ”„ Data Flow & Implementation Details
- **Request Journey**: Browser -> CDN (Hit!) -> [Network] -> App Cache (Hit!) -> Service -> DB Cache (Hit!) -> OS Disk Cache.
- **Edge cases**: **Cache Poisoning.** Injecting bad data into a CDN cache so all users worldwide see a malicious script.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **CDN Trade-off**: High cost per GB, but massive savings on server bandwidth.
- **App Cache Trade-off**: Complex logic for invalidation but highly flexible.
- **DB Cache Trade-off**: Zero code changes required, but limited by DB server RAM size.

---

## 16. What is **rate limiting** and why is it needed?

### 1. ðŸ“Œ Requirements & Clarification
Rate limiting is a strategy to **Limit the number of requests** a user/client can make to a service within a specific time window (e.g., 5 requests per second).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Prevent Abuse**: Stopping DDoS attacks or brute-force logins.
- **Cost Management**: Preventing a single client from consuming all your compute resources (Fair Usage).
- **Stability**: Protecting the system from "Spiky" traffic.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    User --> RL[Rate Limiter]
    RL -->|Pass| Service[Backend]
    RL -->|Limit| Error[429 Too Many Requests]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Algorithms**:
    - **Token Bucket**: Fixed capacity, tokens refill over time. Allows small bursts. (Most common).
    - **Leaky Bucket**: Fixed outflow rate; excess requests overflow/drop. (Smoothens traffic).
    - **Fixed Window**: 100 reqs per minute. (Problem: Spikes at the minute boundary).
    - **Sliding Window Log**: Stores timestamps of every request. (Accurate but high memory).
- **Implementation**: Usually done at the **API Gateway** level using **Redis** to store counters across multiple nodes.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Precision vs. Performance. High-precision limiters (Sliding Window) require more memory/CPU.
- **Mistake**: Not returning a `Retry-After` header. This leaves the client guessing when they can try again.
- **Edge cases**: Determining the "Key" for the limit. Using IP address is risky (many users behind one office Wi-Fi); using `User-ID` or `API-Key` is better.

---

## 17. What is **API Gateway** and where does it fit in architecture?

### 1. ðŸ“Œ Requirements & Clarification
An API Gateway is a server that acts as an **Single Entry Point** for all clients. It decouples the client from the internal microservices structure.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Routing**: Mapping `/orders` to Order-Service and `/users` to User-Service.
- **Security**: Centralized Authentication (JWT check) and SSL termination.
- **Resilience**: Retries and Circuit Breaking.
- **Analytics**: Logging and monitoring all incoming traffic in one place.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    Client[Mobile/Web] --> Gateway[API Gateway]
    Gateway --> Auth[Auth Service]
    Gateway --> Svc1[Order Microservice]
    Gateway --> Svc2[Payment Microservice]
    Gateway --> Svc3[Inventory Microservice]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: Client sends Request -> Gateway interceptor checks Auth -> Gateway looks up Service Registry (Consul/Eureka) -> Gateway forwards to Service A -> Gateway receives response -> Returns to Client.
- **Aggregation**: Sometimes a Gateway calls 3 services and merges their JSON into one response for the client (BFF - Backend For Frontend pattern).
- **Edge cases**: **Latent Bottleneck.** If the Gateway is slow or under-provisioned, the entire system feels slow, even if the microservices are fast.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Centralized Control vs. Single Point of Failure. If the Gateway is down, the whole system is down. (Solution: Deploy multiple Gateway instances behind a Load Balancer).
- **Mistake**: Putting too much **Business Logic** in the Gateway. It should only handle **Infrastructure** concerns.

---

## 18. What is **service discovery** in microservices?

### 1. ðŸ“Œ Requirements & Clarification
In a cloud environment, IP addresses of service instances change constantly (due to auto-scaling or crashes). Service Discovery is the mechanism to **Track and Find** the network location of services dynamically.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Dynamic Inventory**: A central registry of "Who is where."
- **Health Awareness**: Only returning healthy IP addresses.
- **Scale**: Supporting thousands of instances joining and leaving.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    SvcA[Service A] -- 1. Register --> Registry[Service Registry]
    SvcB[Service B] -- 2. Lookup A --> Registry
    Registry -- 3. Return IP --> SvcB
    SvcB -- 4. Call IP --> SvcA
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Client-side Discovery**: The client (or a helper library like ribbon) talks to the Registry, gets the IP, and makes the call.
- **Server-side Discovery**: The client talks to a Load Balancer; the LB talks to the Registry and forwards the request. (Standard in Kubernetes via `kube-proxy`).
- **Tools**: Netflix Eureka, HashiCorp Consul, Zookeeper, Kubernetes Service.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Consistency vs. Availability in the Registry. If the Registry is down, services cannot find each other (Total Failure). Most registries use **CP** or **AP** models based on the CAP theorem.
- **Mistake**: Not setting a "Heartbeat" timeout. If a service crashes but the registry still thinks it's alive, callers will keep hitting a "Dead" IP.

---

## 19. What is **event-driven architecture**?

### 1. ðŸ“Œ Requirements & Clarification
Event-Driven Architecture (EDA) is a design pattern where services communicate by **Producing and Consuming Events** asynchronously, rather than calling each other directly (Request-Response).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Decoupling**: Service A doesn't need to know Service B exists. It just sends an event: "Order Created."
- **Scalability**: Multiple consumers can react to the same event independently.
- **Responsiveness**: The producer doesn't wait for the consumer to finish.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    Producer[Order Svc] -->|Publish| Broker{Kafka / RabbitMQ}
    Broker -->|Subscribe| C1[Email Svc]
    Broker -->|Subscribe| C2[Inventory Svc]
    Broker -->|Subscribe| C3[Analytics Svc]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Events**: A notification of a change in state ("CustomerRegistered", "PaymentFailed").
- **Message Broker**: Acts as the buffer. If the consumer is down, the message stays in the queue until it wakes up.
- **Edge cases**: **Out-of-Order execution.** If Event 2 arrives before Event 1, can your system handle it? (Solution: Use Sequence IDs or Idempotency).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Complexity vs. Resilience. EDA is harder to debug and trace, but it survives traffic spikes and partial system outages better.
- **Trade-off**: Consistency. You must accept **Eventual Consistency.** The email might be sent 5 seconds after the order was saved.
- **Mistake**: Using EDA for things that need an immediate answer (e.g., "Is this username taken?"). Use HTTP for that.

---

## 20. When should you use **synchronous** vs **asynchronous** communication?

### 1. ðŸ“Œ Requirements & Clarification
- **Synchronous**: The caller waits for the receiver to process the request and return a result (e.g., HTTP REST, gRPC).
- **Asynchronous**: The caller sends the request and moves on. The result (if any) is handled later (e.g., Kafka, SQS, Webhooks).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Sync Goals**: Immediate feedback, simpler logic.
- **Async Goals**: Higher throughput, decoupling, survivability.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
| Category | Synchronous | Asynchronous |
| :--- | :--- | :--- |
| **User Experience** | Loading spinner (Wait) | "We will notify you" |
| **Coupling** | High (Receiver must be UP) | Low (Broker acts as buffer) |
| **Complexity** | Low | High (Error handling, retries) |
| **Example** | Login, Payment Authorization | Email sending, Image processing |

### 4. ðŸ”„ Data Flow & Implementation Details
- **Sync Flow**: Thread A starts -> Sends Request -> Thread A Sleeps -> Receiver replies -> Thread A Wakes up -> Returns to User.
- **Async Flow**: Thread A starts -> Sends to Kafka -> Thread A finishes -> [Later] Consumer Thread B picks from Kafka -> Processes -> [Optional] Callback.
- **Edge cases**: **Distributed Transactions.** If Sync fails, we can return error. If Async fails halfway, we need **Sagas** or **Compensating Transactions** to undo the work across multiple microservices.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Latency vs. Resource Utilization. Sync is faster for the user but ties up server threads. Async is efficient for the server but feels "delayed" to the user.
- **Architect's Strategy**: Use **Sync** for the core user-facing journey (Read/Write to DB) and **Async** for everything that happens "after" (Notifications, Analytics, Logs).

---
[⬅️ Back to Index](../../README.md)
