[⬅️ Back to Index](../../README.md)

# Set 10: Microservices Architecture
## Batch 92: Microservices Fundamentals (Questions 1-20)

---

## 2. What is the difference between **monolith** and **microservices**?

### 1. ðŸ—ï¸ Architectural Comparison
```mermaid
graph TD
    subgraph "Monolith"
    M[One App Instance] --> DB1[(Single DB)]
    end

    subgraph "Microservices"
    S1[Order Svc] --> DB2[(Order DB)]
    S2[User Svc] --> DB3[(User DB)]
    S3[Pay Svc] --> DB4[(Pay DB)]
    end
```

### 2. ðŸ“ Comparison Matrix
| Feature | Monolith | Microservices |
| :--- | :--- | :--- |
| **Deployment** | All or nothing (Single artifact). | Independent (Multiple artifacts). |
| **Scaling** | Scale the whole app. | Scale only the bottleneck service. |
| **Tech Stack** | Locked to one language/version. | Polyglot (Each service can use different tech). |
| **Fault Tolerance** | Single bug can crash everything. | Fault is isolated (Bulkhead pattern). |

---

## 9. What is **bounded context** and why is it important?

### 1. ðŸ“Œ Concept
Domain-Driven Design (DDD) principle that defines a boundary within which a particular domain model is relevant and consistent.

### 2. ðŸ—ï¸ Real-world Example
- In **Sales Context**, a `Product` represents price, availability, and description.
- In **Shipping Context**, a `Product` represents weight, dimensions, and warehouse location.
- **Why it matters**: It prevents a single "God Object" from becoming too complex and unmaintainable.

---

## 13. What is a **distributed system**, and why does it make things harder?

### 1. ðŸ“Œ Concept
A collection of independent computers that appears to its users as a single coherent system.

### 2. ðŸ—ï¸ The Complexity (Fallacies of Distributed Computing)
1. **The network is reliable**: FALSE.
2. **Latency is zero**: FALSE.
3. **Bandwidth is infinite**: FALSE.
4. **The network is secure**: FALSE.
5. **Partial Failure**: In a monolith, method call either works or throws exception. In microservices, the network can drop halfway, leading to "Zombie" states.

---

## 19. Can multiple microservices share the same database?

### 1. âš–ï¸ Senior Decision
**Short Answer**: No (Strictly discouraged). 
**Long Answer**: It leads to **Tight Coupling**.
- If Service A changes a column, Service B breaks.
- DB scaling becomes impossible as lock contention increases.
- **Exception**: "Shared Schema" is sometimes used as a temporary migration step, but it is considered a **Distributed Monolith** anti-pattern.

---

## 20. What are the common anti-patterns in microservices?

### 1. ðŸ—ï¸ The "Wall of Shame"
1. **Distributed Monolith**: Services are so tightly coupled that they must be deployed together.
2. **Shared Database**: Multiple services reading/writing to the same tables.
3. **Nano-services**: Breaking things down so small that the network overhead exceeds the business value.
4. **Hard-coded IPs**: Not using Service Discovery.
5. **Lack of Observability**: Deploying 50 services without centralized logging or tracing.

---
[⬅️ Back to Index](../../README.md)
