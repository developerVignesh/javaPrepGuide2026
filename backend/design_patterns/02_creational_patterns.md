[⬅️ Back to Index](../../README.md)

# Set 11: Design Patterns
## Batch 99: Creational Patterns (Questions 21-45)

---

## 21. What is the Factory Pattern?

### 1. ðŸ“Œ Concept
Provides an interface for creating objects in a superclass, but allows subclasses to alter the type of objects that will be created.

### 2. ðŸ—ï¸ Code Example (Java)
```java
public interface Payment { void process(); }
public class CardPayment implements Payment { ... }
public class CryptoPayment implements Payment { ... }

public class PaymentFactory {
    public static Payment getPayment(String type) {
        if ("CARD".equals(type)) return new CardPayment();
        if ("CRYPTO".equals(type)) return new CryptoPayment();
        return null;
    }
}
```

---

## 25. What is the Builder Pattern?

### 1. ðŸ“Œ Concept
Allows you to construct complex objects step by step. It solves the issue of having too many constructor parameters (Telescoping Constructor).

### 2. ðŸ—ï¸ High-Level Diagram
```mermaid
graph LR
    Director[Building Director] --> Builder{Object Builder}
    Builder -->|setID| Obj[Final Object]
    Builder -->|setName| Obj
    Builder -->|build| Obj
```

### 3. ðŸ›¡ï¸ Usage in Real World
Lombok's `@Builder` annotation is the industry standard for this pattern in Java.

---

## 28. What is the Singleton Pattern?

### 1. ðŸ“Œ Concept
Ensures that a class has only one instance and provides a global point of access to it.

### 2. ðŸ—ï¸ Thread-Safe Java Implementation (Bill Pugh Singleton)
```java
public class Singleton {
    private Singleton() {}
    private static class Holder {
        private static final Singleton INSTANCE = new Singleton();
    }
    public static Singleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

---

## 31. How do you create a thread-safe Singleton in Java?

### 1. ðŸ—ï¸ Senior Strategies
1. **Bill Pugh Singleton** (Shown above): Uses the Classloader's thread-safety. (Most efficient).
2. **Enum Singleton**: Prevents serialization and reflection attacks. (Preferred by Effective Java).
3. **Double-Checked Locking**: Using `volatile` keyword and `synchronized` block. (Classic but complex).

---

## 35. What is Object Pool Pattern?

### 1. ðŸ“Œ Concept
Instead of creating/destroying expensive objects (like Database Connections), you keep a "Pool" of initialized objects and "Borrow" them.

### 2. ðŸ—ï¸ Success Story
**HikariCP** and **ElasticSearch ThreadPools** follow this pattern to keep high-performance apps running smoothly.

---

## 39. How is Singleton used internally in Spring?

### 1. âš–ï¸ Senior Decision
Spring's "Singleton" is **different** from the GoF Singleton Pattern.
- **GoF Singleton**: One instance per **ClassLoader**.
- **Spring Singleton**: One instance per **Spring Context (Container).**
Spring manages the lifecycle of these beans via the **Bean Factory**.

---

## 41. What is the difference between Builder and Factory?

### 1. ðŸ—ï¸ Comparison Table
| Feature | **Factory** | **Builder** |
| :--- | :--- | :--- |
| **Goal** | Decide *which* object of a family to create. | Decide *how* to build a single complex object. |
| **Logic** | Returns the whole object immediately. | Builds the object step-by-step. |
| **Focus** | Abstraction and Polymorphism. | Configuration and Customization. |

---

## 43. Why are static factory methods often preferred over constructors?

### 1. ðŸ—ï¸ Senior Reasoning
1. **Descriptive Names**: `Integer.valueOf(10)` vs `new Integer(10)`. (Clearer intent).
2. **Caching**: They can return the same instance (Flyweight pattern) instead of creating a new one every time.
3. **Subtyping**: They can return any subtype of the return type (unlike constructors).

---
[⬅️ Back to Index](../../README.md)
