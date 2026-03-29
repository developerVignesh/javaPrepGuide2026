[⬅️ Back to Index](../../README.md)

# Advanced Core Java (Questions 96-100)

## 96. What is the difference between `Checked`, `Unchecked`, and `Error`? (Consolidated Review)

### 1. ðŸ“Œ Definition
Java failure management is divided into three distinct categories based on their origin and recoverability:
1. **Checked Exceptions**: Anticipated real-world failures (IO, SQL) that the developer **must** handle at compile-time. They inherit from `Exception`.
2. **Unchecked Exceptions**: Programming bugs (NPE, Math errors) that occur at runtime. They inherit from `RuntimeException`. 
3. **Errors**: Terminal system failures (OOM, StackOverflow) that signify the JVM is in an unstable state. Inherit from `Error`.

atleast 200 words.
For a Senior Architect, these three categories represent the **"Layers of Failure Responsibility."**
- **Checked Exceptions** are about **Defensive External Integration**. They acknowledge that the outside world (networks, disks, databases) is unreliable. By forcing a handle-or-declare policy, Java ensures that your application has a defined "Failsafe" strategy for expected environmental issues. 
- **Unchecked Exceptions** are about **Code Correctness**. They are the "Smoke Detectors" of your logic. If an unchecked exception occurs, it means the developer made a mistake (like not checking for null). You don't "handle" these; you fix the underlying code. They are "Fail-Fast" signals that prevent an incorrect program from continuing to run with corrupted data. 
- **Errors** are about **Infrastructure Thresholds**. When an `Error` is thrown, the "Contract of Execution" between the OS and the JVM has been broken. No amount of application-level code can safely recover from these. In a modern **Microservices architecture**, we treat Exceptions with graceful degradation (e.g., return a default value) and Errors with "Node Recyclability" (let the service crash so Kubernetes can restart it on a healthy node). This multi-tiered approach is what makes Java systems exceptionally stable and manageable in global, high-scale production environments.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **System Fragility**: Differentiating between "Expected Failures" and "Bugs" prevents you from accidentally swallowing a logic error when you were only trying to handle a timeout.
2.  **Resource Exhaustion**: Errors ensure that a single buggy thread doesn't destroy the whole system by consuming 100% of the RAM; the JVM halts the offender.
3.  **API Transparency**: Methods that `throws` checked exceptions clearly communicate their risks to the consumer.

**The "Triad" Table:**
| Feature | Checked | Unchecked | Error |
| :--- | :--- | :--- | :--- |
| **Recovery** | Yes | No (Fix code) | Impossible |
| **Compiler** | Enforced | Ignored | Ignored |
| **Origin** | External Env | App Logic | JVM / OS |
| **Hierarchy** | `Exception` | `RuntimeException` | `Error` |

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "Cloud Storage Service." We demonstrate a Checked exception for a missing file, an Unchecked exception for a mathematical error, and an Error for a memory failure.

```java
package com.cloud.fail;

import java.io.FileNotFoundException;

public class Manager {

    public void start() {
        try {
            // 1. CHECKED: Expected real-world issue (File missing)
            loadFile("test.txt");
        } catch (FileNotFoundException e) {
            System.err.println("RECOVERY: Retrying with backup server...");
        }

        try {
            // 2. UNCHECKED: A developer bug (Divide by zero)
            int result = 100 / 0; 
        } catch (ArithmeticException e) {
            System.err.println("BUG: Check your logic! " + e.getMessage());
        }

        // 3. ERROR: Do not catch. System will crash.
        // byte[] crash = new byte[Integer.MAX_VALUE];
    }

    private void loadFile(String p) throws FileNotFoundException {
        throw new FileNotFoundException(p);
    }

    public static void main(String[] args) {
        new Manager().start();
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Checked exceptions often involve **Resource Cleanup** (try-finally). Failing to handle them leads to memory leaks.
- **State & Mutability**: Never "Swallow" an exception (empty catch). This makes the state "Ghostly"â€”the app is broken but pretending to be fine.
- **Scalability**: For building **Reactive Systems**, turn Checked exceptions into "Error Events" in your flux/stream. This keeps the pipeline non-blocking while still maintaining failure awareness.
- **Architecture**: Supports the **Resilience Patterns**. You build "Handled Boundaries" for exceptions and "Dead-Man-Switches" for Errors, ensuring the total system never enters an undefined state.

---

## 97. What is the Java Reflection API? Why is it used?

### 1. ðŸ“Œ Definition
The **Java Reflection API** is a library that allows a running program to inspect and modify its own structure at runtime. By using Reflection (located in `java.lang.reflect`), a program can:
- List all fields, methods, and constructors of a class.
- Instantiate objects without using the `new` keyword.
- Invoke methods dynamically by name.
- Access `private` fields and methods that are otherwise hidden.

atleast 200 words.
For a Senior Architect, Reflection is the **"Secret Sauce" of Java Frameworks**. 
Without Reflection, popular tools like **Spring, Hibernate, and JUnit** would not exist. 
- **Spring** uses reflection to perform **Dependency Injection**. It reads your `@Autowired` annotations and "injects" the required objects into your private fields at runtime. 
- **Hibernate** uses it to map your database columns to your private Java fields without you having to write repetitive `rs.getString("name")` code. 
- **JUnit** uses it to find every method marked with `@Test` and execute them automatically. 
However, Reflection is a **"Double-Edged Sword."** It has two major downsides:
1. **Performance**: Reflection is significantly slower than direct code because the JVM cannot perform its usual optimizations (like inlining) on dynamic calls. 
2. **Security & Type Safety**: Reflection breaks **Encapsulation**. It allows you to mess with private state, which can lead to unstable system behavior.
In production architecture, you should rarely write reflection in your **Business Logic**. Instead, you should benefit from it through well-established frameworks. If you must write custom reflection (e.g., for a plugin system), always cache the `Method` and `Field` objects to minimize the performance penalty of lookup.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Static Coupling**: Without reflection, every class would need to know about every other class at compile-time. Reflection allows for **Dynamic Loading** of plugins and drivers.
2.  **Boilerplate Mappings**: Eliminates the need to write thousands of lines of "JSON-to-Object" conversion code; a generic library can just "reflect" over your class fields.
3.  **Cross-Cutting Concerns**: Allows frameworks to add logging or transaction management across multiple classes without changing their source code (**AOP**).

**Core Reflection Classes:**
- `Class`: Representation of the class in memory.
- `Field`: Representation of a class variable.
- `Method`: Representation of a class function.

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "Miniature Dependency Injector." We show how to automatically instantiate a class and populate its private "Secret Key" without calling a constructor or setter.

```java
package com.framework.magic;

import java.lang.reflect.Field;

class SecureService {
    private String apiKey = "HIDDEN_DEFAULT"; // Private!
    public void printKey() { System.out.println("API KEY: " + apiKey); }
}

public class MirrorApp {
    public static void main(String[] args) throws Exception {
        // 1. DYNAMIC INSTANTIATION
        Class<?> clazz = Class.forName("com.framework.magic.SecureService");
        Object service = clazz.getDeclaredConstructor().newInstance();

        // 2. BREAKING ENCAPSULATION (Reflection Power)
        Field keyField = clazz.getDeclaredField("apiKey");
        keyField.setAccessible(true); // Bypass 'private' check
        keyField.set(service, "REAL_PRODUCTION_KEY_123");

        // 3. DYNAMIC INVOCATION
        ((SecureService)service).printKey();
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Reflection metadata (Method/Field handles) is stored in the **Metaspace**. Caching these handles prevents repeated, expensive lookups and reduces the CPU load of your frameworks.
- **State & Mutability**: Reflection can modify **final** fields (though it's dangerous). This is how frameworks like Jackson populate your immutable `Record` objects from JSON strings.
- **Scalability**: For building **High-Throughput APIs**, minimize reflection in the request path. Use **Source Code Generation** (like MapStruct or LomBok) to do the work at compile-time instead of runtime reflection.
- **Architecture**: Supports the **Hollywood Principle** ("Don't call us, we'll call you"). Frameworks use reflection to call your code based on annotations, reversing the standard control flow of the application.

---

## 98. What are Generics in Java? Why do we need them?

### 1. ðŸ“Œ Definition
**Generics** (introduced in Java 5) allow you to specify the **Type of Data** a class or method can work with using a placeholder, typically `<T>`. For example, `ArrayList<Integer>` tells the compiler that the list should only hold Integer objects. Before generics, collections could hold any `Object`, leading to frequent type-casting errors.

atleast 200 words.
For a Senior Architect, Generics are the **Industry Standard for Type Stability and API Reusability**. 
They serve three primary purposes:
1. **Compile-Time Type Safety**: Generics move errors from **Runtime** (where they crash the app) to **Compile-Time** (where they prevent the build). If you try to add a `String` to an `ArrayList<Integer>`, the IDE warns you instantly.
2. **Elimination of Casting**: Without generics, you'd constantly have to write `(User) list.get(0)`, which is verbose and prone to `ClassCastException`. With generics, the compiler knows the type and inserts the cast automatically. 
3. **Reusable Data Structures**: You can write one `Cache<T>` class that works for `User`, `Order`, or `Product` without duplicating the code for each type. 
A key concept for architects is **Type Erasure**. Java implements generics by "erasing" the type info at compile-time for backward compatibility. This means that at runtime, an `ArrayList<String>` is just an `ArrayList<Object>`. This is why you cannot use primitives with generics (`List<int>`) or check types with `instanceof T`. Understanding these limits is critical when building complex, generic libraries or frameworks that need to maintain type integrity across multiple application layers.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **ClassCastException**: The "Silent Killer" of Java 1.4 apps. Generics eliminated this by ensuring the types are correct before the app even runs.
2.  **Code Duplication**: Before `<T>`, you'd have to write `StringList`, `IntList`, and `UserList` classes to maintain type safety.
3.  **API Readability**: A method returning `List<User>` tells the caller *exactly* what's inside, unlike a raw `List` which is a "Mystery Box."

**Syntax Overview:**
- `<T>`: Type placeholder.
- `<? extends Number>`: **Upper Bound** (Accepts Number and its children).
- `<? super Integer>`: **Lower Bound** (Accepts Integer and its parents).

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "Universal Repository" for a data management system. We use Generics to create one repository that can save any type of business entity while guaranteeing type safety.

```java
package com.data.repo;

import java.util.ArrayList;
import java.util.List;

/**
 * ARCHITECTURE: Generic Repository with one implementation.
 */
class GenericRepo<T> {
    private List<T> db = new ArrayList<>();

    public void save(T item) {
        db.add(item);
        System.out.println("LOG: Saved item of type -> " + item.getClass().getName());
    }

    public T findFirst() { return db.get(0); }
}

public class App {
    public static void main(String[] args) {
        // 1. TYPE SAFE: Only Strings allowed here
        GenericRepo<String> nameRepo = new GenericRepo<>();
        nameRepo.save("Antigravity");

        // 2. TYPE SAFE: Only Integers allowed here
        GenericRepo<Integer> idRepo = new GenericRepo<>();
        idRepo.save(999);

        // nameRepo.save(1234); // COMPILE ERROR! Safety guaranteed.
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Because of **Type Erasure**, generics add zero memory overhead at runtime. An `ArrayList<User>` takes the same space as a `ArrayList<Object>`.
- **State & Mutability**: Use **Wildcards** (`?`) for flexible APIs. For example, `process(List<? extends Shape>)` allows your method to accept lists of `Circle`, `Square`, or `Triangle`.
- **Scalability**: Generics support the **Dry (Don't Repeat Yourself)** principle at scale. You can build a single, highly-optimized filtering engine that works across the entire company's data model by using generic parameters.
- **Architecture**: Supports the **Generic Programming Strategy**. By defining clear type bounds, you create a system that is "Flexible in Input but Strict in Result," which is the gold standard for reliable enterprise APIs.

---

## 99. What is the difference between `Mutable` and `Immutable` objects? How to make an object immutable?

### 1. ðŸ“Œ Definition
1. **Mutable Object**: An object whose state (data) can be changed after it is created. Example: `StringBuilder`, `ArrayList`, or a standard POJO with setters.
2. **Immutable Object**: An object whose state **Cannot** be changed once it is instantiated. Any modification results in the creation of a **New Object**. Example: `String`, `Integer`, `LocalDate`.

To make a class **Immutable** in Java, you must follow 5 rules:
1. Declare the class as **`final`** (no subclasses).
2. Make all fields **`private`** and **`final`** (no direct modification).
3. Do not provide any **Setter** methods.
4. Perform **Deep Copying** of mutable fields in the constructor.
5. Return **Clones** (or unmodifiable views) of mutable fields in Getters to prevent external "Leaking" of reference.

atleast 200 words.
For a Senior Architect, **Immutability is the Key to Concurrent Safety and Predictable State**. 
In a multi-threaded application, mutable objects are "Dangerous Assets." If Thread A is reading a mutable `Order` object while Thread B is changing its `price` field, Thread A might see a "Partial State" or get an incorrect result. To solve this, you either have to use complex, slow Locks (Synchronization) or simply use **Immutable Objects**. 
Immutable objects are **Inherently Thread-Safe**. You can share one `ImmutableConfig` object across 1,000 threads without any locks, and you are 100% guaranteed that it will never change. This "Shareable Safety" is what makes languages like Scala and Clojure so powerful for parallel processing, and Java has adopted this pattern heavily with the introduction of **Records** (Java 14+). 
Furthermore, immutable objects make for perfect **HashMap Keys**. Since their hash code is based on data that never changes, the objects stay in the same bucket forever. In summary, while immutability uses slightly more memory (due to creating new objects), the "Peace of Mind" and performance gains from avoiding Locks make it the default choice for modern, high-concurrency cloud architecture.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Race Conditions**: Immutable objects eliminate the risk of one thread "breaking" an object that another thread is currently using.
2.  **Side Effects**: You can pass an immutable object to a third-party library and be certain that the library won't secretly change your data.
3.  **Historical Integrity**: Immutable objects allow you to "Snapshot" your data. If you have a list of `Price` objects for today, they will still represent "today's prices" tomorrow.

**Comparison Summary:**
- **Mutable**: Faster for frequent updates | Thread-Unsafe | Risk of side effects.
- **Immutable**: safer for shared state | Thread-Safe | Zero side effects.

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "Security Token." Once generated for a user, it must never be altered. We show the implementation of a perfectly immutable class that handles a mutable `Date` field correctly.

```java
package com.secure.entity;

import java.util.Date;

/**
 * ARCHITECTURE: A perfectly immutable class.
 */
public final class SecureToken {
    private final String tokenId;
    private final Date expiry; // Date is MUTABLE!

    public SecureToken(String id, Date exp) {
        this.tokenId = id;
        // RULE 4: Deep Copy. Don't trust the incoming reference!
        this.expiry = new Date(exp.getTime()); 
    }

    public String getTokenId() { return tokenId; }

    public Date getExpiry() {
        // RULE 5: Return a copy, not the original.
        return new Date(expiry.getTime()); 
    }

    @Override
    public String toString() { return "Token[" + tokenId + "] Exp:" + expiry; }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Immutable objects increase the rate of object creation. However, because they are short-lived and non-referential, modern **JVM Garbage Collectors (G1, ZGC)** are specialized to clean them up with nearly zero overhead.
- **State & Mutability**: For objects with 20+ fields, using traditional immutability is clunky. Use the **Builder Pattern** to create the object in a "Mutable" state and then "Freeze" it into an immutable instance calls `.build()`.
- **Scalability**: Immutability is the foundation of **Functional Programming in Java**. By using immutable state, you can transform data using Streams safely across multiple CPU cores without any sophisticated thread-management code.
- **Architecture**: Supports the **Value Object Pattern (DDD)**. By making your "Money," "Address," and "Phone" objects immutable, you ensure your business domain logic stays pure and decoupled from technical database/networking concerns.

---

## 100. What are Records in Java 14+? How are they different from normal classes?

### 1. ðŸ“Œ Definition
A **Record** is a new type of class in Java (introduced as a preview in Java 14, finalized in Java 16) designed to be a transparent carrier for **Immutable Data**. It is a "Concise" class that automatically generates all the boilerplate code:
- **`final` fields** for every component.
- A **Canonical Constructor** that initializes those fields.
- **Getter methods** (e.g., `id()` instead of `getId()`).
- **`equals()`, `hashCode()`, and `toString()`** implementations.

A record is declared with the `record` keyword instead of `class`: `record User(long id, String name) {}`.

atleast 200 words.
For a Senior Architect, Records are the **Death of Boilerplate and the Birth of Data-Oriented Programming**. 
In classic Java, to create a simple "User" data carrier, you'd have to write (or generate via IDE/Lombok) 50+ lines of code for constructors, getters, and equality checks. Records reduce this to **one line**. 
How they differ from standard classes:
1. **Implicit Immutability**: All fields in a record are `final`. You cannot have "Setters." This enforces the **Value Object Pattern** by default.
2. **Restricted Inheritance**: Records are implicitly `final` and cannot extend any class (they already extend `java.lang.Record`). However, they can implement interfaces.
3. **Data Clarity**: A record explicitly states: "I AM my data." A standard class might have hidden state, transient fields, or complex internal logic. A record is a "Transparent Carrier." 
In production systems, Records are the perfect choice for **DTOs (Data Transfer Objects)**, **API Request/Response bodies**, and **Database Row Mappings**. They provide the maximum level of "readability" and "predictability." Because they are inherently immutable and have perfect `hashCode` logic, they are safe for concurrency and safe for storage in Collections. If your class is just a "Bag of Data," you should use a Record; if it implements "Complex Logic and State Transitions," use a Class.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **LomBok Dependency**: Many teams used the LomBok library to hide boilerplate. Records provide a built-in, native alternative, reducing project complexity.
2.  **Incorrect Equality**: Developers often forget to update `equals/hashCode` when they add a new field to a class. Records update these automatically at compile-time.
3.  **Cognitive Load**: Reading a 100-line POJO to find out what 3 fields it actually stores is exhausting. A record puts those 3 fields front and center in the signature.

**Record Constraints:**
- No Instance Fields (only parameters in the head).
- No standard Getter prefix (`name()` not `getName()`).
- Cannot be abstract.

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "Point of Sale" (POS) system. We use a Record to represent a `ProductLineItem`. It's clean, thread-safe, and ready for high-speed serialization.

```java
package com.pos.data;

/**
 * ARCHITECTURE: Modern Record for a Data Transfer Object.
 * Replaces ~60 lines of traditional Java POJO code.
 */
public record ProductLineItem(String sku, int quantity, double price) {

    // 1. VALIDATION: Compact Constructor
    public ProductLineItem {
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative!");
    }

    // 2. BEHAVIOR: You can still add helper methods!
    public double getTotalPrice() {
        return quantity * price;
    }
}

class SalesApp {
    public static void main(String[] args) {
        ProductLineItem item = new ProductLineItem("APP-01", 5, 1.99);
        
        // 3. READ-ONLY ACCESS: Clean, modern getter
        System.out.println("Item: " + item.sku() + " | Total: " + item.getTotalPrice());
        
        // item.sku = "NEW"; // COMPILE ERROR! Immutable.
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Records are stored on the heap like regular objects. However, because they are immutable, they are perfect candidates for the JVM's **Escape Analysis** and **Stack Allocation** optimizations, potentially reducing GC pressure.
- **State & Mutability**: While the Record fields are `final`, if a field points to a **Mutable Object** (like an `ArrayList`), the list itself can still be modified. For true immutability, ensure your record parameters are also immutable types.
- **Scalability**: For **Big Data Pipelines**, Records are superior. They are incredibly easy to serialize into binary formats (like Avro or Protobuf) because their structure is fixed and transparent.
- **Architecture**: Supports the **Data-Oriented Design (DOD)**. You separate your "Logic" (Classes/Services) from your "Information" (Records), making the system easier to test, maintain, and reason about in a distributed microservices environment.

---
[⬅️ Back to Index](../../README.md)
