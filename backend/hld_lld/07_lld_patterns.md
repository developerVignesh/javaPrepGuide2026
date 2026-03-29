[⬅️ Back to Index](../../README.md)

# Set 7: Low-Level Design (LLD)
## Batch 69: Design Patterns in Action (Questions 61-70)

---

## 61. What is the **Factory Pattern** and where is it useful?

### 1. ðŸ“Œ Requirements & Clarification
The Factory Pattern is a **Creational Pattern** that provides an interface for creating objects in a superclass, but allows subclasses to alter the type of objects that will be created. It encapsulates the "Object Creation" logic.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Decouple the client code from the concrete classes it needs to instantiate.
- **Maintainability**: Adding a new object type shouldn't require changing the client code.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class Product { <<interface>> }
    class ConcreteProductA { }
    class ConcreteProductB { }
    class ProductFactory {
        +createProduct(type) Product
    }
    ProductFactory ..> Product
    Product <|.. ConcreteProductA
    Product <|.. ConcreteProductB
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Implementation**: The `Factory` class has a method (often static) that takes a parameter (String/Enum) and returns an instance of the corresponding subclass.
- **Example**: `NotificationFactory.getNotification("SMS")` returns an `SmsNotification` object.
- **Edge cases**: Managing a huge number of subclasses can make the factory method very long (Solution: Use a Map to store factory types).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Simple logic vs. Extensibility. 
- **Senior View**: Avoid hard-coding "new" in your services. Use Factories to keep your business logic clean.

---

## 62. What is the **Strategy Pattern** and where is it useful?

### 1. ðŸ“Œ Requirements & Clarification
The Strategy Pattern is a **Behavioral Pattern** that enables selecting an algorithm's behavior at runtime. It defines a family of algorithms, encapsulates each one, and makes them interchangeable.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Avoid massive `if-else` or `switch` blocks for different logic variants.
- **Goal**: Switch logic dynamically (e.g., changing payment methods).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class Context { -Strategy strategy }
    class Strategy { <<interface>> +execute() }
    class ConcreteStrategyA { +execute() }
    class ConcreteStrategyB { +execute() }
    Context o-- Strategy
    Strategy <|.. ConcreteStrategyA
    Strategy <|.. ConcreteStrategyB
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: The client sets the desired Strategy into the Context. The Context delegates the call to `strategy.execute()`.
- **Example**: `PaymentService` (Context) using `CreditCardStrategy` or `UpiStrategy`.
- **Edge cases**: Ensuring all strategies follow the same interface strictly.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Increased number of classes.
- **Production Choice**: Excellent for "Clean Code." It follows the **Open/Closed Principle** perfectly.

---

## 63. What is the **Singleton Pattern** and where is it dangerous?

### 1. ðŸ“Œ Requirements & Clarification
The Singleton Pattern ensures a class has **Only One Instance** and provides a global point of access to it.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Usage**: Shared resources like Thread Pools, Database Connection Pools, or Configuration Managers.
- **Requirement**: Private constructor, static instance, and global getter.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Thread Safety**: Use "Double-Checked Locking" or "Enum Singleton" in Java to ensure zero race conditions during creation.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Static Access**: `Logger.getInstance().log("msg")`.
- **Initialization**: Lazy (created when needed) vs. Eager (created at startup).
- **Edge cases**: Reflection and Serialization can sometimes create a second instance (unless guarded).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Why it's Dangerous**: 
    1. **Bottleneck**: If everything depends on one global instance, it becomes a contention point.
    2. **Testing**: Global state is hard to reset or mock between unit tests.
    3. **Hidden Dependencies**: Classes using Singletons became "Liar Classes"â€”their constructor doesn't show everything they need.
- **Architect's Advice**: Let **Spring (IoC Container)** manage singletons. Don't write manual ones unless absolutely necessary.

---

## 64. What is the **Builder Pattern** and why is it useful?

### 1. ðŸ“Œ Requirements & Clarification
A **Creational Pattern** that lets you produce complex objects step-by-step. It separate the construction of a complex object from its representation.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Problem**: "Telescoping Constructors" (Constructors with 10 parameters).
- **Goal**: Creating **Immutable** objects with many optional fields.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class User {
        -firstName
        -lastName
        -email
        -isVerified
    }
    class UserBuilder {
        +setFirstName()
        +setLastName()
        +build() User
    }
    UserBuilder ..> User
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Fluent API**: `User.builder().name("John").email("j@g.com").build();`
- **Validation**: Perform field validation inside the `build()` method to ensure the object is in a "Valid State" upon creation.
- **Edge cases**: Forgetting to call `.build()` at the end of the chain.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: More code (The Builder class).
- **Senior View**: Mandatory for DTOs and configuration objects to ensure **Readability** and **Immutability.**

---

## 65. What is the **Observer Pattern** and where is it used in real systems?

### 1. ðŸ“Œ Requirements & Clarification
A **Behavioral Pattern** where an object (Subject) maintains a list of dependents (Observers) and notifies them automatically of any state changes.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Implement "One-to-Many" dependency without tight coupling.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    Subject -->|Notify| Obs1[Email Observer]
    Subject -->|Notify| Obs2[Log Observer]
    Subject -->|Notify| Obs3[Prometheus Observer]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Methods**: `registerObserver()`, `removeObserver()`, `notifyObservers()`.
- **Real-world usage**: 
    - **Spring Events**: `@EventListener` listens to `ApplicationEvent`.
    - **Frontend**: RxJS, Redux, or simple Button click listeners.
    - **Kafka/MQ**: The architectural version of this pattern (Pub/Sub).
- **Edge cases**: **Memory Leaks**. If an observer isn't removed, the subject keeps a reference to it forever.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Flow of execution becomes "Invisible." You don't know who is listening just by looking at the Subject class.
- **Production Choice**: Use for **Decoupling** core logic from secondary tasks (Logging, Metrics, Notifications).

---

## 66. What is the **Adapter Pattern** and when would you use it?

### 1. ðŸ“Œ Requirements & Clarification
A **Structural Pattern** that allows objects with incompatible interfaces to collaborate. It acts as a wrapper between two different systems.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Use Case**: Integrating a 3rd party library whose method names don't match your app's internal interfaces.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    App[My Svc: processData] --> Adapter
    Adapter --> Library[Legacy Lib: get_xml_data]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Implementation**: The Adapter implements your `InternalInterface` and internally holds an instance of the `ExternalLibrary`. It translates the calls.
- **Example**: A `TaxAdapter` that converts your `Order` object into the `StripeTaxRequest` format.
- **Edge cases**: Complex data mapping where the external library requires fields your app doesn't have.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Benefit**: Protects your core business logic from "Contamination" by messy 3rd party APIs.
- **Senior View**: This is an essential part of **"Anti-Corruption Layers"** in Domain-Driven Design.

---

## 67. What is the **Decorator Pattern**?

### 1. ðŸ“Œ Requirements & Clarification
A **Structural Pattern** that lets you attach new behaviors to objects by placing these objects inside special wrapper classes that contain the behaviors.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Alternative to Inheritance**: Instead of creating 50 subclasses for every combination of features, you wrap them.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class Coffee { <<interface>> +cost() }
    class SimpleCoffee
    class CoffeeDecorator { -Coffee base }
    class MilkDecorator { +cost() }
    class SugarDecorator { +cost() }
    Coffee <|.. SimpleCoffee
    Coffee <|.. CoffeeDecorator
    CoffeeDecorator <|-- MilkDecorator
    CoffeeDecorator <|-- SugarDecorator
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Recursive Cost**: `sugar(milk(simpleCoffee)).cost()`.
- **Real-world usage**: **Java I/O**. `new BufferedReader(new FileReader("file.txt"))`.
- **Edge cases**: Getting the order of wrappers wrong (if logic is order-dependent).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Decorator Hell" â€” a long chain of wrappers is hard to debug.
- **Senior View**: Great for adding **Cross-cutting concerns** (Like logging or encryption) to a specific instance without changing the class.

---

## 68. What is the **Template Method Pattern**?

### 1. ðŸ“Œ Requirements & Clarification
A **Behavioral Pattern** that defines the skeleton of an algorithm in the superclass but lets subclasses override specific steps of the algorithm without changing its structure.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Reuse the "High-level flow" while allowing customization of details.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Base Class**: `final void runAlgorithm()` (The skeleton).
- **Abstract Methods**: `step1()`, `step2()` (The "Hooks").

### 4. ðŸ”„ Data Flow & Implementation Details
- **Example**: `DataParser`.
    - **Skeleton**: `Open() -> Parse() -> Close()`.
    - **Subclass A (CSV)**: Implements `Parse()` for comma separation.
    - **Subclass B (FixedLength)**: Implements `Parse()` for character counts.
- **Edge cases**: Ensuring the base skeleton remains relevant for all future subclasses.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: It creates a hard Parent-Child dependency.
- **Production Choice**: Widely used in frameworks like **Spring** (e.g., `JdbcTemplate`).

---

## 69. What is the **Command Pattern**?

### 1. ðŸ“Œ Requirements & Clarification
A **Behavioral Pattern** that turns a request into a stand-alone object that contains all information about the request. This transformation lets you pass requests as a method arguments, delay or queue a request's execution, and support undoable operations.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Decouple the "Invoker" (The button) from the "Receiver" (The logic).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
graph LR
    Invoker --> Command{{Command Object}}
    Command --> Receiver[The Logic]
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Usage**: Undo/Redo logic, Job Queues, Macro recording.
- **Example**: Remote Control. Each button holds a `Command` object (`LightOnCommand`, `GarageOpenCommand`). 
- **Edge cases**: Managing the "History" state for UNDO.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Adds a lot of classes for small operations.
- **Senior View**: Use this when you need **Dynamic Scheduling** or **Transaction History** for user actions.

---

## 70. What is the difference between **Strategy** and **Factory** pattern?

### 1. ðŸ“Œ Requirements & Clarification
This is a common "Gotcha" question.
- **Factory** is about **Building** things. (Creational).
- **Strategy** is about **Doing** things. (Behavioral).

### 2. ðŸ” Scale, Constraints & Design Goals
- **Goal**: Both aim for **Abstraction**, but at different stages of the object lifecycle.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
| Feature | Factory | Strategy |
| :--- | :--- | :--- |
| **Purpose** | To create a specific object type. | To perform an action in a specific way. |
| **Client Interaction** | Client asks "Give me an instance of X." | Client says "Use algorithm X to process this." |
| **Result** | You get an **Object**. | You get a **Result/Action**. |

### 4. ðŸ”„ Data Flow & Implementation Details
- **The Synergy**: Often used together! A **Factory** is used to create the correct **Strategy** object at runtime.
- **Example**: `PaymentFactory.get(type)` returns the correct `PaymentStrategy`. 

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Mistake**: Using a Strategy to create objects, or using a Factory to store business logic.
- **Senior View**: Keep them separate. Factory handles **Lifecycle**; Strategy handles **Execution.**

---
[⬅️ Back to Index](../../README.md)
