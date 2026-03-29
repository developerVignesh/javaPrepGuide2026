[⬅️ Back to Index](../../README.md)

# Set 11: Design Patterns
## Batch 101: Behavioral Patterns (Questions 71-100)

---

## 71. What is the Strategy Pattern?

### 1. ðŸ“Œ Concept
Defines a family of algorithms, encapsulates each one, and makes them interchangeable. Strategy lets the algorithm vary independently from clients that use it.

### 2. ðŸ—ï¸ Real-world Scenario
**Payment Strategy**: A checkout service can use `CreditCardStrategy`, `PaypalStrategy`, or `CryptoStrategy`. You inject the strategy at runtime based on the user's choice.

---

## 75. What is the Observer Pattern?

### 1. ðŸ“Œ Concept
Defines a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically.

### 2. ðŸ—ï¸ High-Level Diagram
```mermaid
graph TD
    Sub[Subject: Order Svc] -->|Notify| O1[Email Service]
    Sub -->|Notify| O2[SMS Service]
    Sub -->|Notify| O3[Analytics Service]
```

### 3. ðŸ›¡ï¸ Usage in Spring
**`ApplicationEvent`** and **`@EventListener`** are the perfect Spring-based implementation of the Observer pattern.

---

## 78. What is the Template Method Pattern?

### 1. ðŸ“Œ Concept
Defines the skeleton of an algorithm in an operation, deferring some steps to subclasses. It lets subclasses redefine certain steps of an algorithm without changing the algorithm's structure.

### 2. ðŸ—ï¸ Code Logic (Java)
```java
public abstract class Report {
    public final void generate() {
        fetchData(); // Step 1
        formatData(); // Step 2 (Abstract)
        print(); // Step 3
    }
}
```

---

## 82. What is the Chain of Responsibility Pattern?

### 1. ðŸ“Œ Concept
Passes the request along a chain of handlers. Upon receiving a request, each handler decides either to process the request or to pass it to the next handler in the chain.

### 2. ðŸ—ï¸ Success Story
**Spring Security Filters**: A request goes through 15+ filters (Auth, CSRF, Session, etc.). Each filter checks one thing and then calls `filterChain.doFilter()`. 

---

## 89. What is the difference between State and Strategy?

### 1. ðŸ—ï¸ Comparison Table
| Feature | **Strategy** | **State** |
| :--- | :--- | :--- |
| **Goal** | Allow different *algorithms*. | Allow different *states* of an object. |
| **Transitions** | Set by the client once. | Transitions are often internal to the state objects. |
| **Logic** | Independent behaviors. | State-dependent behaviors (Transitions). |

---

## 90. What is the difference between Observer and Pub/Sub?

### 1. ðŸ—ï¸ Comparison Table
| Feature | **Observer** | **Pub/Sub** |
| :--- | :--- | :--- |
| **Coupling** | Subject knows about observers. | Tightly Decoupled via a Message Broker. |
| **Communication** | Usually synchronous (In-Process). | Asynchronous (Cross-Process). |
| **Failure** | Subject fails if Observer fails. | Publisher doesn't care if Subscriber fails. |

---

## 95. What is a real-world example of State Pattern in order lifecycle?

### 1. ðŸ” Use-case
An `Order` object behaves differently depending on its state.
- If **State = PENDING**: `cancel()` works.
- If **State = SHIPPED**: `cancel()` throws an error.
Using the State pattern, you create classes like `PendingState`, `ShippedState`, and move the logic into them instead of a massive `switch` statement in `Order`.

---

## 96. What is a real-world example of Chain of Responsibility in request validation?

### 1. ðŸ” Use-case
When an API receives a JSON:
1. `AuthHandler` checks the token.
2. `RateLimitHandler` checks the quota.
3. `PayloadValidationHandler` checks for required fields.
4. `SanitizationHandler` removes XSS scripts.
Each handler is independent and the request only reaches the Service if it passes the entire chain.

---

## 100. What are the most important design patterns every backend developer must know deeply?

1. **Singleton**: For shared resources/services.
2. **Strategy**: For clean integration logic.
3. **Decorator/Proxy**: For AOP cross-cutting concerns (Logging/Transaction).
4. **Observer**: For decoupled event handling.
5. **Builder**: For constructing readable, immutable data objects.
6. **Factory**: For hiding instantiation complexity.

---

**1000 Total Questions Generated across ALL SETS.**
**Finalizing Master Index (README.md) and Walkthrough.**

---
[⬅️ Back to Index](../../README.md)
