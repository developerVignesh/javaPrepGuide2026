[⬅️ Back to Index](../../README.md)

# Set 11: Design Patterns
## Batch 100: Structural Patterns (Questions 46-70)

---

## 46. What is the Adapter Pattern?

### 1. ðŸ“Œ Concept
Acts as a bridge between two incompatible interfaces. It wraps an existing class with a new interface so that it can work with another class.

### 2. ðŸ—ï¸ Real-world Scenario
You have a legacy `SOAPClient` but your microservice only understands `JSON`. You create an **Adapter** that calls SOAP internally but returns JSON to your app.

---

## 49. What is the Decorator Pattern?

### 1. ðŸ“Œ Concept
Allows behavior to be added to an individual object, dynamically, without affecting the behavior of other objects from the same class.

### 2. ðŸ—ï¸ Logic & Thought Process
1. Wrap the original object.
2. Provide the same interface.
3. Add extra logic before or after calling the original.
**Example**: `new BufferedReader(new FileReader("file.txt"))`.

---

## 52. What is the Proxy Pattern?

### 1. ðŸ“Œ Concept
Provides a placeholder or surrogate for another object to control access to it.

### 2. ðŸ—ï¸ High-Level Diagram
```mermaid
graph LR
    Client --> Proxy{Proxy Object}
    Proxy -->|Pre-Access: Security Check| RealObj[Target Object]
    Proxy -->|Post-Access: Logging| RealObj
```

### 3. ðŸ›¡ï¸ Usage in Spring
When you use **`@Transactional`**, Spring creates a **JDK Dynamic Proxy** or **CGLIB Proxy** around your service. The proxy starts the transaction, calls your method, and then commits/rolls back.

---

## 55. What is the Facade Pattern?

### 1. ðŸ“Œ Concept
Provides a simplified interface to a library, a framework, or any other complex set of classes.

### 2. ðŸ—ï¸ Senior Reasoning
- **Monolith to Microservices**: A `CheckoutService` in a monolith often acts as a **Facade**, hiding the complexity of `Inventory`, `Pricing`, `Tax`, and `Payment` subsystems.

---

## 61. What is the Flyweight Pattern?

### 1. ðŸ“Œ Concept
Used to reduce memory usage by sharing as much data as possible with similar objects.

### 2. ðŸ—ï¸ Success Story
**`Integer.valueOf(127)`** uses this pattern. Java caches integers from -128 to 127. If you call `valueOf` for these, you get the same object reference back, saving heap space.

---

## 63. What is the difference between Facade and Adapter?

### 1. ðŸ—ï¸ Comparison Table
| Feature | **Adapter** | **Facade** |
| :--- | :--- | :--- |
| **Goal** | Make two *existing* incompatible interfaces work together. | Provide a *simpler* interface to a complex system. |
| **Logic** | Mapping / Wrapping. | Abstraction / Simplification. |
| **Focus** | Solving interface mismatch. | Solving system complexity. |

---

## 67. How does Spring AOP relate to Proxy Pattern?

### 1. ðŸ—ï¸ Internal Working
Spring AOP is built entirely on top of the **Proxy Pattern**. 
- It intercepts method calls via the proxy.
- It applies "Aspects" (Advice) like Logging, Security, or Transaction management.
- It then delegates the call to the actual "Target" bean.

---

## 70. What is a real-world example of Adapter Pattern in integration systems?

### 1. ðŸ” Use-case
Your company supports 5 different Payment Gateways (Stripe, Paypal, Razorpay, etc.). 
1. Each Gateway has its own SDK and API format.
2. You define an internal `PaymentProvider` interface.
3. You create a `StripeAdapter`, `PaypalAdapter`, etc., that implement your interface and translate the calls to the provider's specific SDK.
4. Your `CheckoutService` only ever talks to the `PaymentProvider` interface.

---
[⬅️ Back to Index](../../README.md)
