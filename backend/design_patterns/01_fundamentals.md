[⬅️ Back to Index](../../README.md)

# Set 11: Design Patterns
## Batch 98: Fundamentals (Questions 1-20)

---

## 1. What is a design pattern?

### 1. ðŸ“Œ Concept
A design pattern is a reusable, generalized solution to a common problem that occurs in a specific context of software design. It is a "Blueprint" rather than finished code.

---

## 4. What are the three main categories of design patterns?

### 1. ðŸ—ï¸ High-Level Classification
1. **Creational**: Focus on how objects are created (Hiding complexity of instantiation).
2. **Structural**: Focus on how classes and objects are composed to form larger structures (Hiding complexity of relationships).
3. **Behavioral**: Focus on how objects communicate and distribute responsibilities (Hiding complexity of logic).

---

## 9. What is the difference between a **design pattern** and an **architecture pattern**?

### 1. ðŸ—ï¸ Comparison Matrix
| Feature | **Design Pattern** | **Architecture Pattern** |
| :--- | :--- | :--- |
| **Scope** | Code/Class Level. | System/Component Level. |
| **Granularity** | Local (Single feature). | Global (Whole app). |
| **Examples** | Singleton, Strategy, Observer. | Microservices, Monolith, Serverless, Layered. |
| **Goal** | Solve coding logic issues. | Solve system-wide scalability and organization. |

---

## 10. What is overengineering in design patterns?

### 1. âš–ï¸ Senior Rule: YAGNI (You Ain't Gonna Need It)
Overengineering occurs when you apply complex patterns where a simple `if-else` or a basic method would suffice.
- **Example**: Creating a `AbstractNotificationStrategyFactory` for a project that only ever needs to send one type of Email.
- **Impact**: Makes code harder to read, maintain, and unit test without adding value.

---

## 13. What is the relationship between design patterns and SOLID principles?

### 1. ðŸ—ï¸ The Logic Flow
- **SOLID**: The "Rules" of good object-oriented design (e.g., Open/Closed Principle).
- **Design Patterns**: The "Implementation" of those rules.
- **Example**: The **Strategy Pattern** is a perfect implementation of the **Dependency Inversion Principle** and the **Open/Closed Principle**.

---

## 15. Why is composition often preferred over inheritance in many patterns?

### 1. ðŸ—ï¸ Technical Reason
- **Inheritance** is static (compile-time). It creates a "Is-A" relationship that is hard to change.
- **Composition** is dynamic (run-time). It creates a "Has-A" relationship. You can swap the behavior of an object at runtime by injecting a different component.
**Slogan**: "Favor Composition Over Inheritance."

---

## 19. How do you explain design patterns in an interview without sounding theoretical?

### 1. ðŸ—ï¸ Senior Strategy: The "Problem-Solution" Framework
Instead of defining the pattern, explain:
1. **The Pain**: "We had 20 identical if-else blocks for different payment types, which broke every time we added a new provider."
2. **The Pattern**: "I introduced the Strategy Pattern..."
3. **The Result**: "...which allowed us to add new providers by just creating a new class, without touching the core logic. (Open/Closed Principle reached)."

---

## 20. Which design patterns are most common in Java/Spring Boot projects?

1. **Singleton**: Every Spring Bean by default.
2. **Proxy**: Used for `@Transactional`, `@Async`, and AOP.
3. **Strategy**: Used for multi-vendor integrations.
4. **Builder**: Used for immutable objects (Lombok `@Builder`).
5. **Template Method**: Used in `JdbcTemplate`, `RestTemplate`.
6. **Observer**: Use for `ApplicationEventPublisher`.
7. **Adapter**: Used to connect external APIs to internal domain models.

---
[⬅️ Back to Index](../../README.md)
