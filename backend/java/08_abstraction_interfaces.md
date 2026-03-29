[⬅️ Back to Index](../../README.md)

# Abstraction & Interfaces (Questions 61-70)

## 61. What is an abstract class? When should you use it?

### 1. ðŸ“Œ Definition
An **Abstract Class** in Java is a class declared with the `abstract` keyword that cannot be instantiated on its own. It serves as a partial blueprint for a group of related subclasses. An abstract class can contain both **Abstract Methods** (methods without a body that must be implemented by subclasses) and **Concrete Methods** (methods with a body that provide shared, default behavior). It can also contain instance variables, constructors, and static members.

atleast 200 words.
For a Senior Architect, an abstract class is used to model an **"Identity-Based" Hierarchy**. You should use it when you have a set of classes that share a common "Core State" and "Default Logic," but also require specific specialization. For example, in a `BasePaymentService` abstract class, you might provide a concrete `logTransaction()` method that every payment type (Credit Card, PayPal) uses identically, while leaving the `processPayment()` method abstract because the actual logic for talking to a bank vs. a crypto wallet is completely different. 
Unlike an interface, an abstract class allows you to define **Internal State** (fields like `protected String apiKey`) that subclasses can inherit and use. Use an abstract class when you want to follow the **Template Method Pattern**, where the parent class defines the skeleton of an algorithm and lets subclasses "fill in the blanks" for specific steps. It is a powerful tool for **Code Reuse** and **Enforcing a Strict Structure** in cases where there is a clear "Is-A" relationship. However, because Java only supports **Single Inheritance**, using an abstract class is a "expensive" architectural choiceâ€”a class can only have one parent, so choosing an abstract class as that parent should be done only when the logical bond is permanent and deep.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Code Duplication**: Without abstract classes, if you had 10 types of "Servers," you'd have to copy/paste the `startServer()` and `stopServer()` logic into every single class.
2.  **Weak Contracts**: In large teams, a developer might create a new `CloudStore` but forget to implement the "Delete" function. An abstract class forces the compiler to catch this error immediately.
3.  **Partial Implementation**: Sometimes a class is "Too General" to exist (like a `Shape`). Abstract classes prevent anyone from saying `new Shape()`, which wouldn't make sense, while still allowing them to share code among `Circle` and `Square`.

**The "Old Way" (Empty Parent Class):**
```java
class Animal { void move() {} } // Subclasses can forget to override this. No enforcement.
```

**The Java Way (Abstract Enforcement):**
```java
abstract class Animal { abstract void move(); } // Subclass MUST implement move().
```

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A high-scale Document Processor framework. The abstract base class handles the file opening/closing and auditing, while subclasses handle specific parsing for PDF, CSV, and Excel.

```java
package com.doc.processor;

/**
 * Demonstrates the Template Method Pattern with an Abstract Class.
 */
abstract class BaseDocumentProcessor {

    // 1. SHARED STATE: Every processor needs a source.
    protected final String sourcePath;

    public BaseDocumentProcessor(String path) {
        this.sourcePath = path;
    }

    // 2. CONCRETE METHOD: Shared logic for all processors.
    public final void process() {
        System.out.println("LOG: Opening file " + sourcePath);
        parseContent(); // Trigger specialized logic
        System.out.println("LOG: Closing file and cleaning up memory.");
    }

    // 3. ABSTRACT METHOD: Must be specialized by Child.
    public abstract void parseContent();
}

class PdfProcessor extends BaseDocumentProcessor {
    public PdfProcessor(String path) { super(path); }
    
    @Override
    public void parseContent() {
        System.out.println("Action: Extracting text from PDF binary stream.");
    }
}

public class MainApp {
    public static void main(String[] args) {
        BaseDocumentProcessor proc = new PdfProcessor("/home/user/manual.pdf");
        proc.process(); // Runs both shared and specialized logic.
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Abstract classes consume memory only through their subclasses. Their concrete methods are stored in the **Metaspace** once and shared by all instances, minimizing the memory footprint for common behavior.
- **State & Mutability**: Use the **`protected final`** modifier for fields in an abstract class that should be read-only for subclasses. This prevents "State Hijacking" by rogue child implementations.
- **Scalability**: Abstract classes allow for **Version Stability**. You can add a new concrete method to an abstract class (with a default body) without breaking existing subclassesâ€”something that was impossible for interfaces before Java 8.
- **Architecture**: This is the heart of **Framework Architecture** (like Spring's `AbstractRepository`). It provides the "90% of code" that is common, allowing the developer to focus only on the "10% of code" that is unique to their business domain.

---

## 62. What is an interface in Java?

### 1. ðŸ“Œ Definition
An **Interface** in Java is a reference type (similar to a class) that serves as a **Formal Contract** for behavior. Traditionally, it was "100% Abstract," containing only constants and abstract method signatures. However, since Java 8 and 9, it has evolved to include **Default Methods**, **Static Methods**, and **Private Methods**. An interface defines **"What a class can do"** rather than **"What a class is"**. A class "Implements" an interface, promising to provide the logic for all defined abstract methods.

atleast 200 words.
For a Senior Architect, an interface is the primary tool for **Decoupling and Dependency Injection**. It represents an **"Acts-As"** relationship. For example, a `User` class is an `Entity`, but it might also implement `Authenticatable` and `Searchable`. Interfaces allow for **Multiple Inheritance of Type**, which class-based inheritance does not. This enables a single class to plug into multiple different systems (e.g., a service can be a `Runnable` for threading, a `Listener` for events, and a `Provider` for data). 
Interfaces are the "Glue" in **Plug-and-Play Architectures**. When you depend on an interface like `PaymentGateway` instead of a concrete `PayPalService`, you can swap the implementation at runtime without changing a single line of your business logic. This makes the system extremely **Testable** (using Mocks) and **Scalable**. Since Java 8, the addition of `default` methods allows interfaces to provide "Optional" behavior without breaking existing implementations, making them more flexible than ever. In modern Java, interfaces are no longer just "empty shells"; they are powerful architectural blueprints for building complex, event-driven, and modular systems.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Tight Coupling**: If Class A depends directly on Class B, you can't test Class A in isolation. Interfaces allow you to insert a "Contract" between them.
2.  **Single Inheritance Limit**: A `Truck` is a `Vehicle`, but it's also `HeavyLoad`. Since it can't extend both, interfaces allow it to "Be" both types.
3.  **API Evolution**: Interfaces allow a library owner to say "This is how you talk to my library" while keeping the "How I built it" completely hidden.

**The "Old Way" (Direct Dependency):**
```java
class Order { 
    PayPalService s = new PayPalService(); // Statically linked to PayPal. Hard to swap.
}
```

**The Java Way (Interface Injection):**
```java
interface PaymentService { void pay(); }
class Order { 
    PaymentService s; // Can be PayPal, Stripe, or a Mock!
}
```

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A Notification Management System. The `Notifiable` interface ensures that any service (User, Billing, System) can be "notified" without the orchestrator needing to know the internal details of the service.

```java
package com.notify.core;

/**
 * The Contract: "If you want to receive alerts, implement this."
 */
interface Notifiable {
    // Implicitly 'public abstract'
    void receiveAlert(String message);

    // Modern Feature: Default method for optional "Health Check"
    default void status() {
        System.out.println("Notification channel is ACTIVE.");
    }
}

class UserProfile implements Notifiable {
    @Override
    public void receiveAlert(String msg) {
        System.out.println("PUSH NOTIFY: Hey User, " + msg);
    }
}

class SystemLogs implements Notifiable {
    @Override
    public void receiveAlert(String msg) {
        System.out.println("DISK LOG: [ALERT] " + msg);
    }
}

public class AlertOrchestrator {
    public static void main(String[] args) {
        Notifiable[] subscribers = { new UserProfile(), new SystemLogs() };

        for (Notifiable s : subscribers) {
            s.receiveAlert("Server is down!"); // Polymorphic call
        }
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Interfaces have no instance fields (only `static final` constants), so they don't contribute to an object's memory size. They are extremely lightweight "Types."
- **State & Mutability**: Historically, interfaces were used to store constants (the **Interface Constant Antipattern**). Avoid this in production; constant should be in their own `final` class or `Enum`.
- **Scalability**: Interfaces are the foundation of **Service Discovery** (like Java SPI). By looking for classes that implement a specific interface in the classpath, you can build systems that automatically detect and load plugins.
- **Architecture**: Supports **S.O.L.I.D Principles**, specifically the **Interface Segregation Principle (ISP)**â€”it's better to have 10 small, focused interfaces than one giant interface that forces classes to implement methods they don't need.

---

## 63. What is the difference between an abstract class and an interface?

### 1. ðŸ“Œ Definition
The choice between an Abstract Class and an Interface is one of the most common architectural decisions in Java. 
1. **Inheritance**: Abstract classes use **Class Inheritance** (`extends`). A class can extend only **one** parent. Interfaces use **Type Implementation** (`implements`). A class can implement **multiple** interfaces.
2. **State**: Abstract classes can have **Instance Fields** (private, protected, public) and a state. Interfaces can ONLY have `public static final` constants (no instance state). 
3. **Constructors**: Abstract classes can have constructors (invoked by children using `super()`). Interfaces **cannot** have constructors.
4. **Member Access**: Methods in an abstract class can be `private`, `protected`, or `public`. Traditionally, all interface methods were implicitly `public`, though modern Java allows `private` methods for internal logic sharing.

For a Senior Architect, an abstract class defines **"Implementation Context"** (how it's made), while an interface defines **"Behavioral Contract"** (what it does). Use an abstract class for a group of closely related classes (e.g., `AbstractServlet` -> `MyServlet`). Use an interface for a role that many unrelated classes might play (e.g., `Runnable` -> `Thread`, `TimerTask`, `Worker`).

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Multiple Roles**: A `Dog` is an `Animal` (Abstract Class) but it's also `Pet` and `Guard` (Interfaces). Without both, you'd have deep, messy inheritance trees.
2.  **Versioning**: Adding a method to an interface (pre-Java 8) broke everything. Abstract classes allowed adding non-abstract methods safely. Now with `default` methods in interfaces, this gap is closing, but abstract classes still "Win" when state is required.
3.  **Encapsulation**: Abstract classes can hide complex work in `private` or `protected` fields. Interfaces expose their main methods to the whole world by default.

**Key Comparison Table:**
| Feature | Abstract Class | Interface |
| :--- | :--- | :--- |
| **Inheritance** | Single (`extends`) | Multiple (`implements`) |
| **State** | Can have instance variables | Constants only (`static final`) |
| **Constructor** | Yes | No |
| **Methods** | Abstract & Concrete | Abstract, Default, Static, Private |
| **Visibility** | Private/Protected/Public | Public (mostly) |

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A File Upload Service. We use an **Abstract Class** for the core "File System" logic and an **Interface** for the "Encryption" behavior, as encryption might be used by objects other than File Processors.

```java
package com.upload.service;

/**
 * 1. Interface: Behavior "Role" (Can be used by ANY object)
 */
interface Encryptable {
    byte[] encrypt(byte[] data);
}

/**
 * 2. Abstract Class: Base "Identity" (Shared logic for all Uploaders)
 */
abstract class BaseUploader {
    protected final String targetBucket;

    public BaseUploader(String bucket) { this.targetBucket = bucket; }

    // Concrete Shared Logic
    public void logUpload(String filename) {
        System.out.println("AUDIT: Uploading " + filename + " to " + targetBucket);
    }

    public abstract void upload(String name, byte[] data);
}

/**
 * Implementation: Inherits identity and implements a role.
 */
class SecureCloudUploader extends BaseUploader implements Encryptable {
    
    public SecureCloudUploader(String bucket) { super(bucket); }

    @Override
    public byte[] encrypt(byte[] data) {
        System.out.println("Applying AES encryption...");
        return data; 
    }

    @Override
    public void upload(String name, byte[] data) {
        logUpload(name);
        byte[] secureData = encrypt(data);
        System.out.println("Finalizing upload to Cloud Storage.");
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Abstract classes are slightly more "heavy" if they contain many instance fields. Interfaces are purely metadata until implemented.
- **State & Mutability**: If your blueprint needs to "remember" anything (like a Counter or a SessionID), use an **Abstract Class**. It is the only place to store non-static state.
- **Scalability**: Interfaces are almost always better for **Microservices Interoperability**. They allow you to define a contract that different teams can implement in wildly different ways.
- **Architecture**: Most modern architects favor **"Interfaces for API, Abstract Classes for Convenience"**. You provide an interface for the user to interact with, and a "Base" abstract class that implements 80% of that interface to make the user's life easier.

---
[⬅️ Back to Index](../../README.md)
