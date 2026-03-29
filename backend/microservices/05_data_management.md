[⬅️ Back to Index](../../README.md)

# Set 10: Microservices Architecture
## Batch 96: Data Management (Questions 76-90)

---

## 79. How do you join data across microservices?

### 1. ðŸ” Senior Strategy
In a monolith, you use a SQL `JOIN`. In microservices, the data is in two different databases.
**Goal**: Get "Order Info" (Service A) and "Customer Name" (Service B).

### 2. ðŸ—ï¸ High-Level Design (HLD)
1. **API Composition**: The Gateway calls both services and joins the JSON in memory. (Slow for large lists).
2. **Data Replication**: Service A listens for "CustomerCreated" events and keeps a local, read-only copy of the customer's name. (Fast, but uses more disk).
3. **CQRS**: A separate "View Database" (e.g., Elasticsearch) that stores pre-joined data for both entities.

---

## 84. What is CQRS and when should it be used?

### 1. ðŸ“Œ Concept
**Command Query Responsibility Segregation**. You use different models (and often different databases) to **Write** data vs **Read** data.

### 2. ðŸ—ï¸ High-Level Diagram
```mermaid
graph TD
    Client[User Client] -->|Command: UPDATE| CA[Command API]
    CA -->|Write| DB_W[(Write DB: Postgres)]
    DB_W -->|Event| Q_Svc[Event Handler]
    Q_Svc -->|Update| DB_R[(Read DB: Redis/ES)]
    Client -->|Query: SELECT| QA[Query API]
    QA -->|Read| DB_R
```

---

## 85. What is event sourcing and when is it useful?

### 1. ðŸ“Œ Concept
Instead of storing the current state of an object (e.g., balance = \$100), you store the entire sequence of events that led to that state (`+10, +50, -20, +60`).

### 2. ðŸ—ï¸ Why it Matters
- **Audit**: You have an immutable log of everything that ever happened.
- **Time Travel**: You can reconstruct the state of the application at any point in history.
- **Replay**: If your Read DB crashes, you can replay the events from day 1 to rebuild the view.

---

## 89. How do you design idempotency keys?

### 1. ðŸ—ï¸ Senior Strategy
- The client generates a unique `x-idempotency-key` (usually a UUID) for every request.
- The server stores this key in a Distributed Cache (Redis) with a TTL (e.g., 24 hours).
- **Logic**:
    - If key exists: Return the **previously stored response**.
    - If key doesn't exist: Process request, store result in Redis, and return response.

---

## 90. How do you manage schema changes in independently deployed services?

### 1. âš–ï¸ Senior Rule: Two-Step Deployment
1. **Step 1: Expand**: Add the new column/table but keep supporting the old code (Backward Compatible).
2. **Step 2: Transition**: Deploy the new service code to start using the new DB fields.
3. **Step 3: Contract**: Remove the old deprecated columns from the DB after all services are migrated.
- **Tools**: Use **Liquibase** or **Flyway** to version your database schema alongside your code.

---
[⬅️ Back to Index](../../README.md)
