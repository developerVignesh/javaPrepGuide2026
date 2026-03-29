[⬅️ Back to Index](../../README.md)

# Set 7: Low-Level Design (LLD)
## Batch 68: LLD Concepts & SOLID (Questions 51-60)

---

## 51. What is Low-Level Design (LLD)?

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Convert High-Level architectural requirements into a **detailed technical blueprint** that a developer can implement directly.
- **Concern**: Internal algorithms, class structures, data structures, and design patterns.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Maintainability**: Code should be easy to change.
- **Extensibility**: Adding a new feature shouldn't require changing existing code.
- **Reusability**: Components should be usable in different contexts.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class SystemHLD {
        +LoadBalancer
        +Database
    }
    class ComponentLLD {
        +Interface Repository
        +Class ConcreteRepository
        +Class Service
        +Enum Status
    }
    SystemHLD ..> ComponentLLD : contains
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Focus**: `User -> Controller -> Service -> Repository`.
- **Logic**: How the `calculateTax()` method handles different tax laws.
- **Edge cases**: Input validation, Error handling, Null safety at the code level.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Over-engineering vs. Under-engineering. Don't add 10 interfaces if 1 concrete class will work forever.
- **Architect's Review**: LLD is the "Contract" between the architect and the developer.

---

## 52. What are the key goals of LLD?

### 1. ðŸ“Œ Requirements & Clarification
LLD is not just about making code run; it's about making it **Live.** The goals are to ensure the codebase remains healthy over years of development.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Readability**: Can a new developer understand the logic in 10 minutes?
- **Testability**: Can we write Unit Tests for every class?
- **Flexibility**: Can we swap the Database or Payment Gateway easily?

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
In a good LLD:
- **Coupling** is LOW (Small side effects).
- **Cohesion** is HIGH (One class does one thing).

### 4. ðŸ”„ Data Flow & Implementation Details
- **Techniques**: Using Dependency Injection to pass dependencies rather than hard-coding them.
- **Pattern usage**: Using "Strategy" to handle multiple algorithms.
- **Edge cases**: Handling concurrency threads inside a local service.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Mistake**: Writing "God Objects" (classes that do everything).
- **Production Choice**: Strictly following the **Single Responsibility Principle.**

---

## 53. What is the role of **classes**, **objects**, and **interfaces** in LLD?

### 1. ðŸ“Œ Requirements & Clarification
- **Interface**: The **What**. A contract defining behavior.
- **Class**: The **How**. The implementation of that behavior.
- **Object**: The **Real-world instance** of the class.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Extensibility**: By programming to an interface, you can add new implementations without changing the calling code.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    direction LR
    class IPaymentProcessor {
        <<interface>>
        +process(amount)
    }
    class StripeProcessor {
        +process(amount)
    }
    class PayPalProcessor {
        +process(amount)
    }
    IPaymentProcessor <|.. StripeProcessor
    IPaymentProcessor <|.. PayPalProcessor
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: High-level module (CustomerService) calls `IPaymentProcessor`. It doesn't know *which* processor it is using.
- **Polymorphism**: At runtime, a specific Object (instance) is injected.
- **Edge cases**: Managing object lifecycle (Spring Beans vs manual `new`).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Abstracting everything behind interfaces adds overhead. Only use an interface if you expect multiple implementations or need to mock for tests.

---

## 54. What is the difference between **abstraction** and **encapsulation** in LLD?

### 1. ðŸ“Œ Requirements & Clarification
- **Abstraction**: Hiding the **Complexity.** Showing only what is necessary (The Remote Control buttons).
- **Encapsulation**: Hiding the **Data.** Protecting internal state via private fields and public methods.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Maintain integrity (Encapsulation) and reduce cognitive load (Abstraction).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Abstraction**: Using `Interface` or `Abstract Class`. 
- **Encapsulation**: Using `private`, `protected`, and `public` keywords.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: User calls `drive()` on a `Car` object. They don't see the `piston_movement` (Abstraction).
- **Encapsulation**: The car has a `fuelLevel`. You can't set it to -50 directly (Encapsulation ensures it stays positive via a `setFuel` method check).
- **Edge cases**: Exposure of internal lists (Always return a copy or unmodifiable list).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Too much abstraction leads to "Spaghetti Abstractions" which are hard to trace.
- **Senior View**: Encapsulation is the **minimum requirement** for any backend code.

---

## 55. What is the role of **inheritance** and **composition** in design?

### 1. ðŸ“Œ Requirements & Clarification
- **Inheritance (IS-A)**: A `SavingAccount` *is an* `Account`. Reusing behavior from a parent.
- **Composition (HAS-A)**: A `House` *has a* `Door`. Building complex behavior by combining simple parts.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Code Reuse and Logical Hierarchy.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class Engine
    class Car {
        -Engine engine
    }
    class Animal {
        +eat()
    }
    class Dog {
        +eat()
    }
    Engine --* Car : Composition
    Animal <|-- Dog : Inheritance
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: In composition, the `Car` delegates the `start()` call to the `Engine.start()`.
- **Hierarchies**: Inheritance allows for **Method Overriding.**
- **Edge cases**: **Circular usage**. Composition is safer than Inheritance which can lead to the "Diamond Problem."

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Inheritance is **Rigid** (Static). Composition is **Flexible** (Dynamic at runtime).
- **Production Choice**: Favor Composition to keep classes small and decoupled.

---

## 56. Why is **composition preferred over inheritance** in many real-world systems?

### 1. ðŸ“Œ Requirements & Clarification
This is a core architectural preference. Inheritance creates a **Tight Coupling** between parent and child. Changing the parent might break 10 children. Composition is more modular.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Maintainability**: Composition allows changing dependencies at runtime.
- **Testability**: Independent components are easier to mock.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Instead of `AdminUser extends StandardUser`, we use `User` having a `List<Permission>`.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: If you need a new type of "Discount," you don't inherit `Order`. You inject a `DiscountStrategy` into `Order`.
- **Code Evolution**: You can add 10 different types of "Engines" to a `Car` without changing the `Car` class.

### 5. âš–ï¸ Trade-offs & Production Considerations
**The "Gorrila/Banana" Problem**: In inheritance, you want a Banana, but you get the whole Gorilla holding the Banana and the entire Jungle behind it. 
**Trade-off**: Composition requires slightly more "Boilerplate" code for delegation.

---

## 57. What are **SOLID principles** and why are they important in LLD?

### 1. ðŸ“Œ Requirements & Clarification
SOLID is an acronym for five design principles that make software designs more understandable, flexible, and maintainable.
- **S**: Single Responsibility.
- **O**: Open/Closed.
- **L**: Liskov Substitution.
- **I**: Interface Segregation.
- **D**: Dependency Inversion.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Reduce "Technical Debt" and avoid "Code Rot."

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
A "Solid" system looks like a collection of **Pluggable Modules.**

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: Each class handles its own part perfectly. No "Deep hierarchies."
- **Example**: If you add a new database, you don't change the Business Service; you just add a new `Repository` implementation (D - Dependency Inversion).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Mistake**: Blindly following SOLID for a 20-line script.
- **Trade-off**: Initial design time vs. Long-term maintenance cost. For enterprise backend apps, **Solid is mandatory.**

---

## 58. What is the **Single Responsibility Principle** (SRP) with a real-world example?

### 1. ðŸ“Œ Requirements & Clarification
**A class should have only one reason to change.** If a class handles database logging AND user business logic, it has two reasons to change.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Maintainability**: If I change the logging format, I shouldn't risk breaking the registration logic.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph TD
    UserSvc[User Service: Registration]
    LogSvc[Log Service: Metrics]
    DB[Postgres Repository]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Refactoring Example**: 
    - *Before*: `LoginService` sends Email + Updates DB + Generates JWT. (Violation).
    - *After*: `LoginService` calls `UserRepo`, `EmailService`, and `TokenProvider`. (SRP compliant).
- **Edge cases**: Confusion between a "Service" and a "Utility."

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: More classes to manage.
- **Architect's View**: SRP results in smaller, cleaner classes where bugs have "No place to hide."

---

## 59. What is the **Open/Closed Principle** (OCP) with a real-world example?

### 1. ðŸ“Œ Requirements & Clarification
**Software entities should be open for extension, but closed for modification.** You should be able to add new functionality without touching existing code.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Zero regressions in old code when adding new features.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
Use **Interfaces** and **Abstract Classes.**

### 4. ðŸ”„ Data Flow & Implementation Details
- **Example**: A `TaxCalculator`.
    - *Wrong*: `if (country == "US") ... else if (country == "UK")`. Adding "India" requires modifying the file.
    - *Right*: `interface TaxStrategy`. Every country has its own class. The Calculator just calls `strategy.calculate()`.
- **Edge cases**: Over-abstraction for things that will literally never change.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Requires foresight. You need to identify where the "Change" is likely to happen and place an interface there.

---

## 60. What is **Dependency Inversion Principle** (DIP) and why is it useful in backend applications?

### 1. ðŸ“Œ Requirements & Clarification
**High-level modules should not depend on low-level modules. Both should depend on abstractions.**
Example: `Service` shouldn't depend on `MySqlRepository`. It should depend on `IRepository`.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Testability**: Allows injecting a `MockRepository` or an `In-memory Repository` during tests.
- **Decoupling**: The business logic is isolated from the "Infrastructure" (DB, API, Filesystem).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    Svc[High-Level Service] --> I[(Abstract Interface)]
    SQLRepo[Low-Level SQL Repo] --> I
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: At runtime, Spring (the IoC container) "Inverts" the control and injects the SQLRepo into the Svc.
- **Implementation**: Constructor Injection is the preferred way.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: More boilerplate (Interfaces).
- **Senior View**: Without DIP, unit testing becomes impossible because you're always testing the logic AND the database connection simultaneously.

---
[⬅️ Back to Index](../../README.md)
