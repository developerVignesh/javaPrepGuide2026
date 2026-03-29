[⬅️ Back to Index](../../../../README.md)

# Advanced Set 1: Multithreading, Java 8+, Streams
## Batch 15: Synchronization & Locks (Questions 21-30)

---

## 21. What is synchronization in Java?

### 1. ðŸ“Œ Definition
**Synchronization** is a mechanism in Java that controls the access of multiple threads to shared resources. It ensures that only one thread can access a "Critical Section" of code at any given time. Synchronization prevents **Race Conditions**, data corruption, and inconsistent state in a multithreaded environment. It is achieved using the **`synchronized`** keyword, which operates on **Monitor Locks** (Intrinsic Locks).

atleast 200 words.
For a Senior Architect, synchronization is the **"Serialization of Memory Access."** 
When multiple threads read and write to the same memory location (like an instance variable in the Heap), the CPU caches of different cores may have different views of that data. Synchronization forces the threads to follow a strict protocol:
1.  **Lock Acquisition**: A thread must acquire the monitor lock before entering a synchronized block.
2.  **Memory Barrier**: Entering a synchronized block creates a "Happens-Before" edge. The JVM ensures that all previously cached data is flushed, and the thread sees the "Master Version" of the heap variable. 
3.  **Exclusive Access**: While one thread is inside, all other threads attempting to enter are put into the **`BLOCKED`** state.
4.  **Lock Release**: When the thread exits, its changes are flushed to main memory, and the lock is passed to the next waiting thread.
In production architecture, synchronization is a **Performance Trade-off**. While it guarantees safety, it kills "Parallelism" by forcing threads into a queue. Over-synchronization is the primary cause of "Lock Contention," where a 64-core server performs worse than a single-core laptop because all 64 cores are fighting for the same single lock. Modern architecture favors **"Lock-Free"** algorithms (like `ConcurrentHashMap`) or **"Thread Local"** state to minimize the need for synchronization while maintaining speed.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Non-Atomic Operations**: An operation like `count++` might look like one step, but in bytecode, it's three: read, increment, and write. Without synchronization, two threads can read the same value and overwrite each other's work.
2.  **Visibility Issues**: Prevents threads from reading "Stale Data" stuck in an L1/L2 CPU cache.
3.  **Ordering Issues**: Prevents the JVM or CPU from "Reordering" instructions in a way that breaks program logic.

**Two Types of Synchronization:**
- **Instance Synchronization**: Locks specific instance of the object.
- **Static Synchronization**: Locks the entire Class object.

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "Shared Inventory" system. Without synchronization, if 100 threads sell 1 item each, the final stock might be 50 (Incorrect). With synchronization, it is guaranteed to be 0.

```java
package com.concurrency.sync;

public class InventoryManager {
    private int stock = 100;

    // ARCHITECTURE: Synchronized method ensures mutual exclusion
    public synchronized void sell() {
        if (stock > 0) {
            stock--;
            System.out.println(Thread.currentThread().getName() + " sold 1 unit. Left: " + stock);
        }
    }

    public int getStock() { return stock; }

    public static void main(String[] args) throws InterruptedException {
        InventoryManager im = new InventoryManager();
        
        // 100 threads trying to sell simultaneously
        for (int i = 0; i < 100; i++) {
            new Thread(im::sell).start();
        }
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Every Java object has a **Monitor** in its header. Synchronization doesn't require extra objects, but it increases CPU usage due to context switching of blocked threads.
- **State & Mutability**: Use **Coarse-grained** synchronization for simplicity or **Fine-grained** (atomic variables) for performance.
- **Scalability**: For building **Real-Time Payment Gateways**, minimize the synchronized section. Instead of synchronizing the whole "ProcessOrder" method, only synchronize the "DebitBalance" line. This is called **Lock Striping**.
- **Architecture**: Supports the **Mutual Exclusion Principle**. By building synchronized boundaries, you create a "Safe Zone" where business invariants (like Balance >= 0) are always respected.

---

## 22. Why do we need synchronization?

### 1. ðŸ“Œ Definition
We need synchronization because, in a multithreaded environment, multiple threads share the same **Process Memory (Heap)**. Without a control mechanism, threads can interfere with each other's writes, leading to **Data Corruption**, **Lost Updates**, and **Inconsistent State**. Synchronization provides the "Traffic Lights" that ensure shared data is modified predictably.

atleast 200 words.
For a Senior Architect, synchronization is about solving the **"Three Horsemen of Multithreading"**:
1.  **Atomicity**: Tasks like updating a `Long` or incrementing a variable are not atomic. In a 32-bit JVM, writing a 64-bit `long` might be done in two 32-bit writes. If another thread reads the value mid-way, it sees a "Half-written" number that never actually existed. Synchronization makes the entire operation look like a single, atomic "Atomic Transaction."
2.  **Visibility**: Modern CPUs use "L1/L2 Caches" for speed. If Thread A writes a value to a variable, that value might stay in its CPU's cache and never be seen by Thread B on another core. Synchronization forces the caches to sync with **Main Memory (RAM)**.
3.  **Ordering**: Compilers and CPUs perform "Instruction Reordering" to optimize performance. For a single thread, this is fine. But for multithreading, it can be fatal (e.g., executing the constructor body *after* assigning the memory address). Synchronization creates a barrier that prevents this reordering.
In a production-level **Microservice**, if you don't sync your shared session counters or cache metrics, your analytics will be "Garbage." You might see 1,000 requests in the logs but only 850 in the database count. Synchronization is the "Truth Provider" for your application's state.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Lost Update**: Two threads increment `X` simultaneously; the result is `X+1` instead of `X+2`.
2.  **Dirty Reads**: A thread sees a state that was partially modified but aborted or not yet finalized.
3.  **Heisenbugs**: Multithreading bugs that only appear under load and disappear when you try to debug them (because the debugger slows down the threads, changing the race condition timing).

**The Cost of No Sync:**
- Non-deterministic behavior.
- Data leaks (financial or logistical).
- System crashes due to corrupted object pointers.

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "Counter Service." We show why the "intuitive" `count++` fails without synchronization.

```java
package com.concurrency.sync;

public class AtomicFail {
    private int unsafeCount = 0;
    private int safeCount = 0;

    public void unsafeIncrement() { unsafeCount++; }
    
    public synchronized void safeIncrement() { safeCount++; }

    public static void main(String[] args) throws InterruptedException {
        AtomicFail demo = new AtomicFail();
        Runnable r = () -> {
            for(int i=0; i<1000; i++) {
                demo.unsafeIncrement();
                demo.safeIncrement();
            }
        };

        Thread t1 = new Thread(r);
        Thread t2 = new Thread(r);
        t1.start(); t2.start();
        t1.join(); t2.join();

        System.out.println("Unsafe Result: " + demo.unsafeCount); // Likely < 2000
        System.out.println("Safe Result: " + demo.safeCount);     // Exactly 2000
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Synchronization involves a **Wait-Set** inside the JVM. Blocked threads don't use CPU, but they keep their memory active.
- **State & Mutability**: The need for synchronization is a direct result of **Shared Mutable State**. If your objects are **Immutable**, you don't need synchronization at all (this is the core of high-performance architecture).
- **Scalability**: For **Ad-Click Counters** or **Page View Trackers**, don't use `synchronized`. Use **`LongAdder`** or **`AtomicLong`**, which use "Compare-And-Swap" (CAS) instructions provided by the hardware for 10x better performance.
- **Architecture**: Supports the **Thread-Safe Singleton Pattern**. It ensures that even if 100 threads try to initialize a shared resource at once, only one succeeds, preventing resource leaks and initialization crashes.

---

## 23. What is the difference between synchronized method and synchronized block?

### 1. ðŸ“Œ Definition
1. **Synchronized Method**: The entire body of the method is synchronized. It locks the instance object (`this`) for non-static methods or the Class object for static methods. 
2. **Synchronized Block**: Allows you to synchronize only a specific part of the code inside a method. It gives you the flexibility to choose a specific "Lock Object" to synchronize on.

atleast 200 words.
For a Senior Architect, this is a choice between **Simplicity and Throughput**. 
- **The "Method" Bias**: Using `public synchronized void doWork()` is the easiest way to make a class thread-safe. However, it is a **Coarse-Grained Lock**. If the method takes 5 seconds to complete (e.g., 4s of I/O and 1s of writing to a shared variable), every other thread will be blocked for the full 5 seconds. 
- **The "Block" Performance**: A synchronized block allows you to reduce the **"Lock Hold Time."** You can perform the expensive 4s I/O *outside* the block and only enter the synchronized section for the 1s required to update the shared data. This dramatically improves the "Critical Path" and allows for better scalability. 
- **Lock Control**: A block allows you to use a "Private Lock Object" (`private final Object lock = new Object();`). This is safer than synchronizing on `this`, because an external user of your class could also synchronize on your object, causing a **Unexpected Deadlock**. By using a private lock, you have absolute control over who gets access to your critical section.
In modern production code, we **always prefer Synchronized Blocks** unless the entire method logic is strictly about modified shared state. Smaller synchronized sections mean less "Lock Contention" and happier CPUs.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Blocker Logic**: Prevents unrelated logic (like logging or formatting) from stalling other threads.
2.  **Monitor Injection**: Prevents malicious or poorly written outside code from locking your internal resources by locking on your object's instance.
3.  **Fine-grained Concurrency**: Allows one class to have two different locks for two unrelated shared variables, allowing two threads to run inside the same object simultaneously on different tasks.

**Comparison Summary:**
| Feature | Synchronized Method | Synchronized Block |
| :--- | :--- | :--- |
| **Scope** | Entire Method | Custom lines of code |
| **Lock Object** | Always `this` or `Class` | Any Object |
| **Flexibility** | Low | High |
| **Contention** | High (Coarse) | Low (Fine-grained) |

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "Payment Processor." We perform an expensive external API call (I/O) and then update local balance. Only the balance update needs synchronization.

```java
package com.payment.logic;

public class TransactionProcessor {
    private double balance = 1000.0;
    private final Object balanceLock = new Object();

    public void deposit(double amount) {
        // NON-SYNCHRONIZED: Expensive logic doesn't block others
        System.out.println("Processing API validation for " + amount);
        try { Thread.sleep(2000); } catch (Exception e) {}

        // SYNCHRONIZED BLOCK: Only lock the critical section
        synchronized (balanceLock) {
            this.balance += amount;
            System.out.println("Balance updated to: " + balance);
        }
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Synchronized blocks produce slightly more bytecode but are much more memory-favorable under heavy load by keeping threads `RUNNABLE` for longer.
- **State & Mutability**: Ensure your private lock objects are **`final`**. If the lock reference changes, different threads will be synchronizing on different objects, destroying the thread-safety.
- **Scalability**: For **Microservices**, this is the foundation of **Pipelining**. By minimizing lock time, you ensure that your service can handle thousands of concurrent requests without the response time decaying linearly.
- **Architecture**: Supports the **Lock Minimization Pattern**. It reinforces the idea that an architect should only protect what is absolutely necessary, leaving the rest of the application free to run in parallel.

---

## 24. What is the lock used by a synchronized instance method?

### 1. ðŸ“Œ Definition
When a thread enters a non-static (instance) synchronized method, it automatically acquires the **Monitor Lock** (Intrinsic Lock) associated with that specific **Instance of the object (`this`)**. If another thread tries to call ANY synchronized instance method on the same object, it will be blocked until the first thread releases the lock.

atleast 200 words.
For a Senior Architect, this is a question of **Scope and Intent**. 
- **The "this" Object**: Every object in Java has a "Header" (Mark Word) that stores its lock state. When a thread executes `synchronized void method()`, it is effectively updating the header of the `this` instance to say "I am owned by Thread X." 
- **Object-Level Locking**: It is important to realize that the lock is on the **Object**, not the method. If you have `methodA()` and `methodB()` both marked as `synchronized` in the same class, they both share the same lock. Thread 1 cannot run `methodA()` while Thread 2 is running `methodB()` on the same object. They are mutually exclusive across the whole object instances. 
- **Isolation**: However, locks are **Private to each Instance**. If you have two different objects of the same class (`obj1` and `obj2`), two threads can call synchronized methods on them simultaneously. Thread 1 calling `obj1.syncMethod()` and Thread 2 calling `obj2.syncMethod()` will not block each other. 
In production-scale **Middleware**, we must be careful. If a class is used as a "Singleton" across the entire application, the instance lock effectively becomes a "Global Lock," which can become a massive performance bottleneck. In such cases, using synchronized methods is often a bad architectural choice compared to using fine-grained locks or lock-free data structures.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **State Smearing**: Prevents two threads from updating two different fields of the same object in a way that leads to an invalid combined state.
2.  **Default Safety**: Provides a "one-word" way to ensure an object's internal state is protected from external interference.
3.  **Monitor Re-entrancy**: Java locks are re-entrant. If `methodA()` calls `methodB()` (both synchronized), the same thread can enter `methodB()` without blocking itself.

**Key Rule**:
- Lock = **The current object instance (`this`)**.
- Impact = **All other synchronized methods on the SAME instance are blocked**.

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "User Preferences" object. Two different settings must stay in sync.

```java
package com.user.settings;

public class UserPref {
    private String theme = "Dark";
    private String lang = "EN";

    // This locks 'this'
    public synchronized void updateTheme(String t) {
        this.theme = t;
    }

    // This also locks 'this'. Thread 1 in updateTheme blocks Thread 2 here.
    public synchronized void updateLang(String l) {
        this.lang = l;
    }

    public static void main(String[] args) {
        UserPref myPref = new UserPref();
        // Accessing myPref will be safe across multiple threads
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: The lock state in the object header uses a few bits for a "Lightweight Lock" and upgrades to a "Heavyweight Lock" (OS Mutex) only when there is actual contention.
- **State & Mutability**: Never lock on objects that are **publicly accessible** if you can avoid it. A malicious user could lock your object and Never release it, causing a Denial of Service.
- **Scalability**: For **High-Volume Cache Systems**, this is often too slow. We use **`ReadWriteLock`** where multiple threads can read the settings simultaneously, and only block when a write (update) occurs.
- **Architecture**: Supports the **Object Monitor Pattern**. It treats the object as a "Safe House" where data is protected by a single, automatic door.

---

## 25. What is the lock used by a synchronized static method?

### 1. ðŸ“Œ Definition
When a thread enters a **Static Synchronized Method**, it acquires the **Monitor Lock** associated with the **`java.lang.Class` object** of that class. This is different from instance locking. Because there is only one Class object per JVM (for a given ClassLoader), a static synchronized method effectively provides a **Global Lock** for that entire class, across all instances.

atleast 200 words.
For a Senior Architect, Static Synchronization is a **Global Serialization Point**. 
- **The Class Object**: When the JVM loads a class (e.g., `User.class`), it creates a special object in the **Metaspace** to represent that class's structure. This is the object that gets locked during a static synchronized call. 
- **Independence from Instance Locks**: A static synchronized method and an instance synchronized method **Do Not block each other**. Why? Because they are locking different objects. Thread A can be inside `static synchronized void updateRegistry()` (locking `User.class`) while Thread B is inside `synchronized void updatePassword()` (locking `userInstance1`). They can run in parallel. 
- **Usage Context**: We use static synchronization for **Global State Management**. For example, a "Global Connection Counter" or a "Sequence Generator" that must be unique across all objects of that class. 
In production code, static synchronization is a **"Red Flag" for performance**. Because it blocks ALL threads across ALL instances of the class, it is a massive bottleneck. In a high-traffic app, if 1,000 requests are hitting different instances of a class, but they all need to call one static synchronized method, you have effectively turned your 64-core server into a 1-core server. Use **`AtomicLong`** or **Distrubuted Locks (Redis)** instead of static synchronization for better global scaling.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Global Data Races**: Protects variables marked as `static` (which are shared across all instances).
2.  **Consistency in Factories**: Ensures that a "Singleton Factory" only creates one instance of a resource across the entire application.
3.  **JVMwide Registry**: Safeguards a shared list of active sessions or configurations managed at the class level.

**Key Rule**:
- Lock = **The Class Reference (`ClassName.class`)**.
- Impact = **Blocks ALL static synchronized methods for ALL threads in the JVM**.

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "Global Sequence ID Generator." It must ensure that no two objects ever get the same ID, regardless of which instance creates them.

```java
package com.system.core;

public class IDGenerator {
    private static long nextId = 0;

    // ARCHITECTURE: Static lock ensures JVM-wide uniqueness
    public static synchronized long getNextId() {
        return ++nextId;
    }

    public static void main(String[] args) {
        // Even with two different objects, the lock is SHARED via Class object
        IDGenerator gen1 = new IDGenerator();
        IDGenerator gen2 = new IDGenerator();
        
        System.out.println(IDGenerator.getNextId());
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: The Class object lock is stored in the **Metaspace** (Java 8+), not the Heap.
- **State & Mutability**: Static synchronization is particularly useful for **Lazy loading of Singletons** (Double-Checked Locking pattern, though specialized with volatile).
- **Scalability**: For **Distributed Systems**, static synchronization is **Useless**. It only locks threads on a *single server instance*. To lock across multiple servers, you must use a **Distributed Lock** like ZooKeeper or Redisson.
- **Architecture**: Supports the **Singleton Coordinator Pattern**. It ensures that high-level, global operations are performed atomically across the entire application lifecycle.

---

## 26. What is an intrinsic lock or monitor lock?

### 1. ðŸ“Œ Definition
An **Intrinsic Lock** (also known as a **Monitor Lock**) is a built-in locking mechanism that is part of every single Java object. In Java, synchronization is built around these locks. When you use the `synchronized` keyword, you are telling the JVM to acquire and release the intrinsic lock of the target object.

atleast 200 words.
For a Senior Architect, the "Monitor" is a **Conceptual Wrapper** around an Object's health. 
It consists of three parts:
1.  **The Lock**: A bit-flag in the object's header that indicates if it's "Owned" by a thread.
2.  **The Entry Set**: A queue of threads that are `BLOCKED` and waiting for the lock to become free.
3.  **The Wait Set**: A queue of threads that have released the lock (via `wait()`) and are `WAITING` for a notification (`notify`) to rejoin the competition.
The key property of Intrinsic Locks is that they are **Re-entrant**. This means if a thread holds the lock for Object A, it can enter other synchronized methods on Object A without blocking itself. This is critical for inheritance (e.g., a subclass synchronized method calling `super.syncMethod()`). 
In production-grade systems, we distinguish between **Intrinsic Locks** (synchronized) and **Extrinsic Locks** (Java's `ReentrantLock` class). Intrinsic locks are managed entirely by the JVM and are "Structured" (they MUST be released in the same method they were acquired). Extrinsic locks are managed by the developer and are "Unstructured" (you can lock in method A and unlock in method B). While the JVM has optimized intrinsic locks heavily in recent years (via Biased Locking and Lock Inflation), extrinsic locks are still preferred for complex features like timeouts, interruptible locks, and fairness policies.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Automatic Management**: Developers don't have to manually create "Lock objects" for every data structure; they can just use the data structure itself.
2.  **Self-Deadlock**: Re-entrancy prevents a thread from getting stuck waiting for a lock it already owns.
3.  **Clean Syntax**: Provides a declarative way (`synchronized`) to define safety boundaries without low-level `lock/mutex` boilerplate.

**Properties of Intrinsic Locks:**
- Re-entrant.
- Exclusive (Mutual Exclusion).
- Implicit (JVM manages acquisition and release).

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: Demonstrating Re-entrancy. An object calling its own synchronized methods.

```java
package com.concurrency.internals;

public class ReentrantDemo {

    public synchronized void taskA() {
        System.out.println("Entering Task A");
        // ARCHITECTURE: Re-entrancy allows this. 
        // Monitor lock knows the current thread already owns it.
        taskB(); 
        System.out.println("Exiting Task A");
    }

    public synchronized void taskB() {
        System.out.println("Inside Task B");
    }

    public static void main(String[] args) {
        new ReentrantDemo().taskA();
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: The "Mark Word" in the object header (8 bytes on a 64-bit JVM) stores the lock info. If the thread is "Biased" towards a single thread, no OS-level syscall is even made.
- **State & Mutability**: Monitor locks have a **"Fairness"** issue. The JVM doesn't guarantee which waiting thread will get the lock next (usually LIFO or random), which can lead to **Thread Starvation**.
- **Scalability**: For **High-Latency Operations**, intrinsic locks are dangerous because they can't be "Timed out." If a thread inside a synchronized block hangs, every other thread waits forever.
- **Architecture**: Supports the **Structured Concurrency Pattern**. By tying the lock to the object and the method scope, Java ensures that 99% of synchronization needs are met with safe, predictable code.

---

## 27. Can two threads execute two different synchronized methods of the same object simultaneously?

### 1. ðŸ“Œ Definition
**No.** If two methods of the same object are both marked as `synchronized`, they share the **Same Monitor Lock**. When one thread enters method A, it acquires the object's lock. Any other thread attempting to enter method B on the same object will be **Blocked** until the first thread exits method A and releases the lock.

atleast 200 words.
For a Senior Architect, this is a **Fundamental Scaling Constraint**. 
- **The "Lock-per-Object" Rule**: In Java, synchronization is **not method-level**; it is **object-level**. The `synchronized` keyword on a method signature is just a convenience for `synchronized(this) { ... }`. 
- **The Contention Problem**: Imagine a `HeavyAccount` object with `withdraw()` and `updateAddress()` methods. Both are synchronized. If a thread is busy updating the user's address (which might take time due to a DB check), another thread cannot withdraw money from that account. These two operations are logically unrelated but technically coupled by the single object lock. 
- **Solving the Bottleneck**: To fix this, we use the **"Fine-Grained Locking Pattern."** Instead of synchronizing the methods, we create two private lock objects: `private final Object balanceLock = new Object();` and `private final Object profileLock = new Object();`. We then use synchronized blocks inside the methods. This allows one thread to update the address while another withdraws money *simultaneously* on the same object, doubling the throughput of your application. 
Understanding that `synchronized` methods create "Mega-Locks" is the key to identifying performance bottlenecks during **Code Reviews**. In high-concurrency production systems, we almost always move away from synchronized methods towards more specific lock strategies.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **State Consistency**: Ensures that "Method A" doesn't see an object in an intermediate, invalid state created by "Method B."
2.  **Simplicity**: Provides a broad safety net that protects *all* synchronized parts of an object with one simple keyword.
3.  **Mutual Exclusion**: Guarantees that the object's "Identity" is only owned by one execution path at a time.

**Wait, what about Non-Synchronized methods?**
- A thread **CAN** execute a non-synchronized method while another thread is in a synchronized method. Synchronization only blocks threads from *other synchronized* sections.

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: Demonstrating the "Lock Handoff." Thread 1 in Method A blocks Thread 2 in Method B.

```java
package com.concurrency.sync;

class DualAction {
    public synchronized void methodA() {
        System.out.println("Thread 1: Inside A...");
        try { Thread.sleep(3000); } catch (Exception e) {}
        System.out.println("Thread 1: Finished A.");
    }

    public synchronized void methodB() {
        System.out.println("Thread 2: Inside B!");
    }
}

public class LockingApp {
    public static void main(String[] args) {
        DualAction obj = new DualAction();
        new Thread(obj::methodA).start();
        new Thread(obj::methodB).start(); // This will WAIT for 3 seconds
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: The `BLOCKED` thread is parked by the OS, using zero CPU cycles, but its presence increases the size of the JVM's "Monitor Registry."
- **State & Mutability**: This behavior is why **Lombok's `@Synchronized`** existsâ€”it generates a private lock instead of synchronizing on `this`, avoiding these common architectural bottlenecks.
- **Scalability**: For building **Real-Time Data Pipelines**, use **Non-Blocking Data Structures** (like `ConcurrentLinkedQueue`) to allow threads to read and write without these sweeping object-level locks.
- **Architecture**: Supports the **Encapsulated Invariant Strategy**. By locking the whole object, you ensure that complex, multi-field rules are never broken, even if they span across multiple methods.

---

## 28. What is race condition?

### 1. ðŸ“Œ Definition
A **Race Condition** is a situation in multithreading where the final outcome of a program depends on the **Unpredictable Timing** (or "race") of multiple threads. It occurs when two or more threads access a shared resource simultaneously, and at least one thread is performing a write operation without proper synchronization.

atleast 200 words.
For a Senior Architect, a Race Condition is a **"SchrÃ¶dinger's Bug."** 
It is a logical failure that arises from the **Non-Atomic** nature of most code. 
- **The "Read-Modify-Write" cycle**: The most common type is the "Counter Increment." In Java, `x++` is actually:
    1. Read `x` from memory to register.
    2. Add 1 to register.
    3. Write register back to memory.
If Thread A and Thread B perform this simultaneously, they might both read `x=10`. Both increment to `11`. Both write `11` back. One update is **Lost**, and the final value is `11` instead of `12`. 
- **The "Check-Then-Act" cycle**: This is even more dangerous. Imagine code that says: `if(balance >= 100) { withdraw(100); }`. If two threads "check" the balance simultaneously when it's exactly 100, they both pass the check. Both then "act," resulting in a balance of `-100`. 
- **Production Impact**: Race conditions are the hardest bugs to find because they are **Intermittent**. They might happen once in 1,000,000 executions when the CPU scheduler happens to switch threads at the exact "wrong" nanosecond. In high-traffic systems (like an E-commerce flash sale), race conditions can lead to **"Double-Spend"** attacks or over-selling inventory. Eliminating them requires identifying every **"Interleaving Point"** and protecting them with Atomic variables or Synchronized blocks.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed (Why we find them):**
1.  **Shared Mutable State**: If data was immutable, there would be no race.
2.  **Lack of Atomicity**: Hardware cycles are shorter than high-level code steps.
3.  **Indeterminism**: The OS scheduler is essentially random in its timing, making thread overlaps inevitable.

**Types of Race Conditions:**
- **Read-Modify-Write**: (e.g., counters, updates).
- **Check-Then-Act**: (e.g., lazy initialization, withdrawals).

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: An "Incorrect Singleton." Two threads "Check" if the instance is null, and both "Act" by creating a new one, leading to TWO singletons in the JVM.

```java
package com.concurrency.race;

class UnsafeLogger {
    private static UnsafeLogger instance;

    public static UnsafeLogger getInstance() {
        // CHECK: Two threads can enter here at the same time
        if (instance == null) {
            // ACT: Both threads create a NEW object
            instance = new UnsafeLogger();
            System.out.println("LOG: New instance created by " + Thread.currentThread().getName());
        }
        return instance;
    }
}

public class RaceApp {
    public static void main(String[] args) {
        for(int i=0; i<5; i++) {
            new Thread(UnsafeLogger::getInstance).start();
        }
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Use **`volatile`** in the Double-Checked Locking pattern to prevent race conditions during singleton initialization and ensure memory visibility.
- **State & Mutability**: Race conditions are solely a problem of **Mutability**. By adopting "Functional Programming" and "Immutable Data Transfer Objects (DTOs)," you eliminate the very possibility of race conditions.
- **Scalability**: For **Distributed Microservices**, race conditions happen at the **Database level**. Use **Optimistic Locking** (version columns) or **Pessimistic Locking** (SELECT ... FOR UPDATE) to prevent them across multiple servers.
- **Architecture**: Supports the **Atomic Transaction Strategy**. By identifying "Check-Then-Act" zones, you ensure that every business decision made by your software is based on "Current and Exclusive" data.

---

## 29. What is critical section in multithreading?

### 1. ðŸ“Œ Definition
A **Critical Section** is the part of a program that accesses a shared resource (like a variable, a file, or a socket) that must not be concurrently accessed by more than one thread. To prevent data corruption, a critical section should be protected by a mechanism that ensures **Mutual Exclusion**â€”meaning only one thread can be "inside" that section at a time.

atleast 200 words.
For a Senior Architect, the Critical Section is the **"Bottleneck of Safety."** 
It represents the "Synchronous Core" of your otherwise parallel application. 
- **Identification**: Every time your code modifies a shared object (`list.add()`, `database.update()`, `metric.increment()`), you are dealing with a critical section. Identifying these sections is the most important part of a **Concurreny Design Review**. 
- **Size Matters**: The **Size** of your critical section determines your maximum throughput. If your critical section is too large (e.g., wrapping a whole 2-second method in synchronization), you are serializing your app. If it's too small (e.g., protecting the write but not the read), you are vulnerable to race conditions. 
- **The "Lock Guard"**: In Java, we typically use the `synchronized` block or a `ReentrantLock` to "guard" the critical section. A thread "Acquires the guard" before entering and "Releases the guard" when leaving. 
In production systems like **Message Queues (Kafka/RabbitMQ)**, the critical section is the point where a message is taken off the queue and assigned to a worker. If this section is not protected, a message might be processed twice. If it is protected but slow, the whole consumer pipeline stalls. The goal of a high-end architect is to **Minimize the Critical Section to its absolute minimum**, ideally just a few nanoseconds, or to eliminate it entirely using Atomic variables.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **State Smearing**: Prevents multiple threads from "Smearing" their changes into each other, creating a corrupt final state.
2.  **Order of Operations**: Ensures that a series of steps (Read -> Update -> Log) are executed as a single, uninterrupted unit.
3.  **Resource Integrity**: Protects non-thread-safe resources (like `HashMap` or `ArrayList`) from being corrupted by concurrent access.

**Critical Section Rules:**
- Must provide **Mutual Exclusion**.
- Must have **Bounded Waiting** (no thread should wait forever).
- Must be as **Short as possible**.

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: Updating a "Total Revenue" variable across 1000 sales threads.

```java
package com.concurrency.theory;

public class RevenueTracker {
    private double totalRevenue = 0;
    private final Object lock = new Object();

    public void recordSale(double amount) {
        // NON-CRITICAL: Logging and preparation
        System.out.println("Processing sale...");

        // CRITICAL SECTION: Modifying shared state
        synchronized (lock) {
            totalRevenue += amount;
        } // EXIT CRITICAL SECTION

        // NON-CRITICAL: Finishing up
        System.out.println("Sale recorded.");
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Use **Scoped Synchronization** to keep the critical section small.
- **State & Mutability**: If your critical section includes I/O (like a DB call), use **`ReentrantLock.tryLock()`** with a timeout so your threads don't block indefinitely if the DB is slow.
- **Scalability**: For **High-Volume Metrics**, use **`LongAdder`**, which splits the critical section into multiple "sub-cells" (Lock Striping), allowing different threads to update the same metric simultaneously without waiting for one single lock.
- **Architecture**: Supports the **Single Responsibility Principle**. By cleanly defining where the "Critical Work" happens, you make the threading logic of your application obvious and easier to audit for bugs.

---

## 30. What is thread safety?

### 1. ðŸ“Œ Definition
**Thread Safety** is a property of a piece of code (a class, method, or data structure) that guarantees it will function correctly and maintain its internal invariants when accessed by multiple threads simultaneously. A thread-safe component ensures that no race conditions are possible and that the shared state remains consistent regardless of the execution interleaving.

atleast 200 words.
For a Senior Architect, Thread Safety is the **"Contract of Reliability."** 
It is not a binary switch but a spectrum of implementation strategies. We achieve thread safety through four primary techniques:
1.  **Immutability**: The ultimate thread safety. If an object cannot change (e.g., `String`, `LocalDate`, `Record`), it is inherently thread-safe. No synchronization is needed.
2.  **Statelessness**: A method that only uses local variables (Stack) and doesn't touch shared state (Heap) is inherently thread-safe. This is why "Pure Functions" are preferred in modern reactive programming.
3.  **Encapsulation & Synchronization**: Using `synchronized` or `Locks` to protect access to a shared mutable variable. This is the most common but most "Dangerous" way due to performance costs and deadlock risks.
4.  **Concurrent Data Structures**: Using Java's built-in thread-safe collections (like `ConcurrentHashMap` or `CopyOnWriteArrayList`) which use internal high-optimized locking strategies.
In a production-level **Fintech application**, thread safety is the difference between a successful platform and a lawsuit. If your "Ledger" class is not thread-safe, your accounts will never balance. Thread safety ensures that your business logic is **Deterministic in a Non-Deterministic World**. An architect's job is to choose the most efficient thread-safety strategy for each componentâ€”using Immutability for DTOs, Statelessness for Services, and specialized Concurrent Collections for Caches.

### 2. ðŸ” Why It Exists / Problem It Solves
**Technical Pain Points Addressed:**
1.  **Explosive Corruption**: Prevents the "Infinite Loop" that can happen when a `HashMap` is resized by two threads at once.
2.  **Data Loss**: Ensures that "Updates" from different threads are cumulative, not destructive.
3.  **Application Crashes**: Eliminates the `ConcurrentModificationException` and `NullPointerException` that arise from unstable cross-thread state.

**The Hierarchy of Thread Safety:**
- **Level 1 (Best)**: Immutability.
- **Level 2**: Thread-Local storage (give each thread its own copy).
- **Level 3**: Concurrent Collections (internal safety).
- **Level 4**: Manual Synchronization (Locks).

### 3. ðŸ­ Real-Time Use Case (Full Implementation)
**Scenario**: A "Thread-Safe User Session Cache." We use `ConcurrentHashMap` to provide safety without the bottleneck of a single global lock.

```java
package com.concurrency.safe;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    // ARCHITECTURE: Thread-safe by delegating to a specialized collection
    private final Map<String, String> sessions = new ConcurrentHashMap<>();

    public void login(String userId, String token) {
        sessions.put(userId, token); // Atomic and safe
    }

    public String getToken(String userId) {
        return sessions.get(userId); // Atomic and safe
    }

    public static void main(String[] args) {
        SessionManager manager = new SessionManager();
        // 100 threads can login/logout simultaneously without any corruption
    }
}
```

### 4. âš™ï¸ Production-Grade Implementation Details
- **Memory & Resource Management**: Thread-safe collections use "Striped Locking" to minimize memory overhead while maximizing throughput.
- **State & Mutability**: Prefer **`java.util.concurrent.atomic`** package for simple numeric counters.
- **Scalability**: For building **Massive Multiplayer Games**, use **"Actor Model"** or **"Single-Threaded Event Loop"** (like Node.js or Vert.x) where only one thread ever touches the state, making thread-safety trivial by design.
- **Architecture**: Supports the **Robustness Principle**. A thread-safe system is predictable, testable, and capable of taking full advantage of the power of modern multi-core processors.

---
[⬅️ Back to Index](../../../../README.md)
