[⬅️ Back to Index](../../README.md)

# Set 7: Low-Level Design (LLD)
## Batch 72: Practical Thinking & Tips (Questions 91-100)

---

## 91. How do you decide between **interfaces** and **abstract classes**?

### 1. ðŸ“Œ Requirements & Clarification
- **Interface**: A contract of "What" an object can do. (Can Fly, Can Eat).
- **Abstract Class**: A partial implementation of "Who" an object is. (Is a Bird, Is a Vehicle).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Rule of Thumb**: Use an **Interface** if you want to define a common behavior for unrelated classes. Use an **Abstract Class** if you want to share code among closely related classes.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Interface**: Multiple inheritance is supported. (A class can implement 5 interfaces).
- **Abstract Class**: Only one parent is allowed.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **Strategy Pattern** uses Interfaces. **Template Method Pattern** uses Abstract Classes.
- **Example**: 
    - `BaseService` (Abstract Class) provides common logging/auth logic for all services.
    - `Payable` (Interface) is implemented by `Employee` and `Vendor`.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Interface Pollution" vs "Deep Hierarchies." 
- **Senior View**: In modern Java/C#, prefer **Interfaces** because they are less rigid and allow for easier unit testing.

---

## 92. How do you handle **circular dependencies** between classes?

### 1. ðŸ“Œ Requirements & Clarification
A circular dependency occurs when `Class A` depends on `Class B`, and `Class B` depends on `Class A`. This prevents the application from starting in many IoC containers (like Spring).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Clean architecture where dependencies flow in one direction.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Ways to Break the Cycle:
1. **Interface Injection**: Introduce `Interface C` that both depend on.
2. **Setter Injection**: Instead of constructor injection, use setters (last resort).
3. **Move Logic**: Take the common logic and place it in a third `Class C`.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Example**: `OrderService` needs `PaymentService` to confirm payment. `PaymentService` needs `OrderService` to update status.
- **Fix**: Move the "Status Update" logic to an `Observer` or a `SharedStateRepository`.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Mistake**: Using `@Lazy` in Spring to hide the problem. This is a "Code Smell."
- **Architect's Advice**: A cycle usually indicates that your classes are **too tightly coupled** or their responsibilities are not clearly defined.

---

## 93. How do you handle **exception handling** in a layered architecture?

### 1. ðŸ“Œ Requirements & Clarification
- **Layers**: Controller -> Service -> Repository.
- **Goal**: Catch errors where they can be "Handled," not just "Logged."

### 2. ðŸ” Scale, Constraints & Design Goals
- **Consistency**: All errors should return a structured JSON response to the client.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Custom Exceptions**: `ResourceNotFoundException`, `BusinessValidationException`.
- **Global Handler**: `@ControllerAdvice` in Spring to catch all unhandled exceptions globally.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: Repository throws `DataAccessException` -> Service catches and throws `DomainException` -> Controller catches and returns `400/500`.
- **Logic**: **Never catch `Exception` (Generic).** Always catch specific ones.
- **Rules**: Log the `StackTrace` only once at the point of origin or the global handler, not in every layer (to avoid "Log Bloat").

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Checked vs. Unchecked exceptions.
- **Senior View**: Use **Unchecked Exceptions (RuntimeException)** for 99% of backend work to avoid "throws clause" pollution in your business interfaces.

---

## 94. How do you design for **concurrency** in a singleton service?

### 1. ðŸ“Œ Requirements & Clarification
In Spring, Beans are **Singletons** by default. If your service has a class-level `count` variable, it will be shared (and corrupted) by 100 concurrent threads.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Thread Safety**: Zero shared mutable state.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Primary Rule**: **Keep Services Stateless.** Use local variables inside methods (which are stored on the thread stack and thus thread-safe).

### 4. ðŸ”„ Data Flow & Implementation Details
- **If state is needed**:
    - Use `AtomicInteger` or `AtomicReference`.
    - Use `ConcurrentHashMap` instead of `HashMap`.
    - Use `synchronized` or `ReentrantLock` for critical sections.
    - Use `ThreadLocal` for data that belongs to a specific request (like `UserID`).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Locking slows down the system. Use **Optimistic Locking/Atomic** variables wherever possible to avoid blocking threads.

---

## 95. How do you handle **resource cleanup** (DB connections, Sockets) in LLD?

### 1. ðŸ“Œ Requirements & Clarification
Resources like file handles or database connections are finite. Forgetting to close them leads to "Leaks" that crash the server after 2 days.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Ensure cleanup even if an exception occurs.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Technique**: **Try-with-Resources** (Java) or `using` block (C#).
- **Mechanism**: The `AutoCloseable` interface.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Manual Flow**: `try { ... } finally { connection.close(); }`
- **Automatic Flow**: `try (Connection conn = dataSource.getConnection()) { ... }`.
- **Edge cases**: Closing a resource that is already closed (must be idempotent).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Complexity.
- **Architect's Strategy**: Use **Connection Pools** (like HikariCP). They manage the "Open/Close" for you, and your code just "Borrows" and "Returns" the connection.

---

## 96. How do you design for **testability** in LLD?

### 1. ðŸ“Œ Requirements & Clarification
Code that is "Design correctly" is inherently "Testable." If itâ€™s hard to test, the design is probably bad.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Mock all external dependencies (DB, API).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Dependency Injection**: NEVER do `new SubService()` inside a class. Pass it via the constructor.
- **Seams**: Use Interfaces so you can inject a `MockImplementation`.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Handling Static Methods**: Avoid them; they are a nightmare to mock. (Use a wrapper instead).
- **Handling Current Time**: Don't use `new Date()`. Inject a `Clock` service so you can "Freeze" time in your tests.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Writing more interfaces.
- **Senior View**: High testability reduces "Regressions" and allows you to refactor code with 100% confidence.

---

## 97. What is the **N+1 problem** and how to avoid it in LLD?

### 1. ðŸ“Œ Requirements & Clarification
The N+1 problem occurs when you fetch a list of entities (the "1") and then perform an additional query for each item (the "N") to fetch related data. 
Example: Fetching 100 Orders and then firing 100 queries to get Customer details for each order.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Performance**: N+1 can kill a database even with 10 users.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Solution**: **Join Fetching** or **Eager Loading.**

### 4. ðŸ”„ Data Flow & Implementation Details
- **SQL fix**: `SELECT o.*, c.* FROM orders o JOIN customers c ON o.cust_id = c.id`.
- **ORM fix (Hibernate)**: Use `@EntityGraph` or `JOIN FETCH` HQL queries.
- **Batching**: Use `@BatchSize(20)` to fetch related data in chunks of 20 instead of 1-by-1.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Over-fetching" (Eager) vs "Lazy-loading errors" (N+1).
- **Architect Choice**: Use **Lazy Loading** by default, but explicitly use **JOIN FETCH** in the specific repository methods that need the full data.

---

## 98. What is the difference between **Data Transfer Object (DTO)** and **Domain Entity**?

### 1. ðŸ“Œ Requirements & Clarification
- **Entity**: An object that represents a row in your Database. It has an ID and a lifecycle.
- **DTO**: A simple POJO used to carry data between processes (e.g., Service to API).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Security**: Don't expose internal Database fields (like `hashed_password`) to the UI.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    DB[(Database)] --> Entity
    Entity --> Mapper[ModelMapper / MapStruct]
    Mapper --> DTO
    DTO --> Json[REST API]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Isolation**: Changes in the DB schema shouldn't break the public API. The Mapper handles the transformation.
- **Validation**: DTOs often have `@NotBlank` validation annotations for the incoming API requests.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Boilerplate" code for mapping.
- **Senior View**: **Always use DTOs.** Passing JPA Entities directly to the UI causes "LazyInitializationException" and "Infinite Recursion" during JSON serialization.

---

## 99. How do you handle **versioning** in an API/LLD?

### 1. ðŸ“Œ Requirements & Clarification
As requirements change, your code must support old clients while offering new features to new clients.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Backwards Compatibility**: Don't break existing mobile apps.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Options:
1. **URI Versioning**: `/v1/orders`, `/v2/orders`. (Most common/readable).
2. **Header Versioning**: `Accept: application/vnd.app.v1+json`.
3. **Query Param**: `/orders?version=1`.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Handling in Code**: 
    - Keep two different DTOs (`OrderV1Response`, `OrderV2Response`).
    - The Service layer should ideally handle the "Latest" logic and have a `Transformer` to downgrade data to the V1 format.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Maintenance tax. You have to support "Legacy" controllers for months/years.
- **Architect Strategy**: Use a **Deprecation Policy.** Annotate old endpoints with `@Deprecated` and return a `Warning` header.

---

## 100. Final Interview Tips: How to stay calm and structured during HLD/LLD rounds.

### 1. ðŸ“Œ Requirements & Clarification
The interview is a **Collaborative Discussion**, not a test.

### 2. ðŸ“ˆ The "Interview Algorithm"
1. **Ask Clarifying Questions**: (How many users? Global or local? Read or Write heavy?).
2. **Define High-Level Scope**: (I will design the API Gateway, Order Service, and Notification System).
3. **Draw the Diagram**: (Explain the data flow).
4. **Go Deep**: (Discuss DB indices, Caching, and Fault tolerance).
5. **Trade-offs**: (Acknowledge that your system is not perfect. "If I had more time/budget, I would add X").

### 3. ðŸ’¡ Senior Mindset
- **Don't jump to tools.** Don't say "I will use Kafka" in the first 10 seconds. Explain the **Problem** that justifies Kafka.
- **Handle Failure.** Always mention what happens if a service or DB goes down.
- **Listen to the Interviewer.** If they steer you towards a specific component, they likely want to see your depth there.

### 4. ðŸ›‘ Red Flags to Avoid
- **Silence.** Talk while you draw.
- **Arrogance.** If they suggest an alternative, say "That's a valid approach, here's the trade-off compared to mine."
- **Small Thinking.** Don't forget that production systems need Logging, Auth, and Monitoring.

### 5. âœ¨ Final Words
Architecture is the art of **Choosing which problems you want to have.** Every decision has a downside. Identify the downside of your own design proactivelyâ€”that is what distinguishes a **Senior Architect.**

---
[⬅️ Back to Index](../../README.md)
