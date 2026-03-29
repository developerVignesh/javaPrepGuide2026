[⬅️ Back to Index](../../README.md)

# Set 8: Concurrency & Performance
## Batch 76: Java Concurrency Use-cases (Questions 31-40)

---

## 31. Counter increment in multi-thread â†’ best approach?

### 1. ðŸ” Scenario & Requirements
A web server needs to count total requests across all user sessions.
**Goal**: Perform millions of increments per second with zero data loss and minimal overhead.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph LR
    Threads[1000s of Threads] --> Counter{AtomicInteger}
    Counter --> CAS[CPU Hardware: CMPXCHG]
    CAS --> Memory[Incremented Value]
```

### 3. ðŸ”„ Implementation Details
- **Option A (Synchronized)**: `public synchronized void inc() { count++; }`. (Very slow due to thread context switching).
- **Option B (AtomicInteger)**: `count.incrementAndGet()`. (Fast, uses non-blocking CAS).
- **Option C (LongAdder)**: (Best for extremely high volume).
```java
private LongAdder counter = new LongAdder();
public void inc() {
    counter.increment();
}
```

### 4. âš–ï¸ Trade-offs & Production Considerations
- **AtomicInteger**: Excellent for general use. However, under **Extreme Contention** (many threads hitting the same variable), CAS will fail repeatedly, wasting CPU cycles on retries.
- **LongAdder**: Internally uses a "Cell" array to split the counter across multiple CPU cores, reducing contention. This is the **Production Standard** for high-throughput metrics.

---

## 32. High-frequency counter â†’ Atomic vs synchronized?

### 1. ðŸ—ï¸ Comparison Matrix
| Feature | `synchronized` | `AtomicInteger` | `LongAdder` |
| :--- | :--- | :--- | :--- |
| **Logic** | Blocking (Pessimistic) | Non-blocking (CAS) | Striped (Cell-based) |
| **Throughput** | Low | High | Very High |
| **CPU Usage** | Low (Thread sleeps) | High (Spin-lock retries) | Medium |

### 2. ðŸ”„ Selection Decision
- Use **synchronized** if the operation is complex (more than just a counter).
- Use **AtomicInteger** if you need a specific value at any moment (`get()`).
- Use **LongAdder** if you only care about the *final* sum (e.g., total requests handled) and can tolerate slightly expensive `sum()` calls.

---

## 33. Read-heavy config â†’ volatile vs lock?

### 1. ðŸ” Scenario & Requirements
A global `Map` or `Configuration` object that is read by 10,000 threads per second but updated only once every hour.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph LR
    Readers[Threads 1...N] -->|Read Ref| Volatile[Volatile Reference]
    Writer[Admin Thread] -->|Swap Ref| Volatile
    Volatile --> Config[ immutable Configuration Object]
```

### 3. ðŸ”„ Implementation Details
- **The Wrapper**:
```java
public class ConfigManager {
    private volatile Configuration currentConfig; // The 'Magic' is in volatile

    public Configuration getConfig() {
        return currentConfig; // No lock needed, ultra-fast read
    }

    public synchronized void update(Details d) {
        this.currentConfig = new Configuration(d); // One atomic swap
    }
}
```

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Volatile**: No locking overhead for readers. Since the object is immutable, once a reader gets the reference, it can read safely. 
- **Senior View**: This is the **Highest Performance** pattern for "Read-Mostly" shared data.

---

## 34. Multiple reads, few writes â†’ which lock to use?

### 1. ðŸ“Œ Definition & Concept
Use `ReentrantReadWriteLock`. 

### 2. ðŸ—ï¸ Internal Working
- **Read Lock**: Multiple threads can acquire the read lock simultaneously as long as no writer is active.
- **Write Lock**: Only one thread can acquire the write lock. No readers are allowed.

### 3. ðŸ” Implementation Details
```java
private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();

public void readData() {
    rwLock.readLock().lock();
    try { /* Read */ } finally { rwLock.readLock().unlock(); }
}

public void writeData() {
    rwLock.writeLock().lock();
    try { /* Write */ } finally { rwLock.writeLock().unlock(); }
}
```

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Mistake**: Using a ReadWriteLock when writes are frequent. The cost of maintaining the read-count metadata is higher than a simple `synchronized` lock. 
- **Production Choice**: Use **StampedLock** (Java 8+) for even better performance via "Optimistic Reading."

---

## 35. Implement thread-safe singleton â†’ how?

### 1. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph TD
    User --> Service[Singleton.getInstance]
    subgraph "The Holder Pattern"
    Service --> Holder[Static Inner Class]
    Holder --> Instance[Final Static Instance]
    end
```

### 2. ðŸ”„ Implementation Details
- **Option A (Enum Singleton)**: (Simplest & Best).
```java
public enum MyService { INSTANCE; }
```
- **Option B (Initialization-on-demand Holder)**:
```java
public class MyService {
    private static class Holder {
        private static final MyService INSTANCE = new MyService();
    }
    public static MyService getInstance() { return Holder.INSTANCE; }
}
```
The JVM guarantees that `Holder` is loaded (and `INSTANCE` created) only when `getInstance()` is called, and class loading is thread-safe by default.

---

## 36. Double-checked locking â†’ what problem does it solve?

### 1. ðŸ“Œ Definition & Concept
A pattern used to implement **Lazy Initialization** of a singleton while avoiding the overhead of a full `synchronized` method on every call.

### 2. ðŸ—ï¸ Design Flow (LLD)
```mermaid
graph TD
    Call[Call getInstance] --> Check1{Is Null?}
    Check1 -- No --> Return[Return Instance]
    Check1 -- Yes --> Lock[Synchronize Class]
    Lock --> Check2{Still Null?}
    Check2 -- Yes --> Create[Create Instance]
    Check2 -- No --> Return
```

### 3. ðŸ”„ Implementation Details
```java
private static volatile MyService instance; // Must be VOLATILE

public static MyService getInstance() {
    if (instance == null) { // First check (no lock)
        synchronized (MyService.class) {
            if (instance == null) { // Second check (with lock)
                instance = new MyService();
            }
        }
    }
    return instance;
}
```

### 4. âš–ï¸ Trade-offs & Production Considerations
- **Why Volatile?**: In Java, `new MyService()` is not atomic (it 1. allocates space, 2. runs constructor, 3. assigns address). Without volatile, a thread might see Step 3 before Step 2 due to reordering, and get a **partially constructed object.**

---

## 37. Shared cache map â†’ HashMap vs ConcurrentHashMap?

### 1. ðŸ—ï¸ Comparison Matrix
| Feature | `HashMap` | `ConcurrentHashMap` |
| :--- | :--- | :--- |
| **Thread-Safety** | No | Yes |
| **Locking** | None | Bucket-level Striping (v8 uses CAS) |
| **Performance** | Fast (unsafe) | Very Fast (safe) |
| **Null Keys** | Allowed | NOT Allowed |

### 2. ðŸ”„ Scenario Decision
- **Never use HashMap** in a multi-threaded environment. It can cause an **Infinite Loop** during rehashing, eating 100% CPU.
- **ConcurrentHashMap** is the standard. It allows thousands of threads to read and write to different parts of the map simultaneously without blocking each other.

---

## 38. Lazy initialization in multi-thread â†’ how to handle?

### 1. ðŸ” Scenario & Requirements
Loading a heavy database connection or a configuration file only when the first user needs it.

### 2. ðŸ—ï¸ Design Flow (LLD)
- **Problem**: If 10 threads call `initialize()` at the same time, we might create 10 connections.
- **Solution**: Use **Initial-on-demand Holder** (Batch 35) or **AtomicReference.compareAndSet()**.

### 3. ðŸ”„ Implementation Details
```java
private final AtomicReference<HeavyObj> ref = new AtomicReference<>();

public HeavyObj get() {
    HeavyObj val = ref.get();
    if (val == null) {
        val = new HeavyObj();
        if (ref.compareAndSet(null, val)) {
            return val;
        } else {
            return ref.get(); // Someone else won the race
        }
    }
    return val;
}
```

---

## 39. Avoid blocking threads â†’ what approach?

### 1. ðŸ“Œ Definition & Concept
Blocking threads is expensive (Context switching, stack memory usage). We should aim for **Non-blocking / Reactive** patterns.

### 2. ðŸ—ï¸ Component & Class Design
- **Tool 1**: `CompletableFuture`. Instead of waiting for a DB call, you provide a "callback" to run when it finishes.
- **Tool 2**: **Atomic / Lock-free structures.** Use CAS instead of `synchronized` locks.
- **Tool 3**: **Reactive Streams (Project Reactor / Java 21 Virtual Threads).**

### 3. ðŸ”„ Real-world Use Case
Instead of 200 threads waiting for I/O from a database, use 1 thread with **Async I/O** (NIO) that handles many connections, or use **Virtual Threads (Project Loom)** which are "cheaper" to block.

---

## 40. High contention scenario â†’ how to optimize locking?

### 1. ðŸ“Œ Definition & Concept
Contention occurs when many threads compete for the same lock, creating a bottleneck.

### 2. ðŸ—ï¸ Optimization Strategies
1. **Lock Stripping**: Don't use one global lock. Use an array of 16 locks and lock by `hash(id) % 16`. (This is what `ConcurrentHashMap` did in Java 7).
2. **Lock Splitting**: If one lock protects two independent variables, split it into two locks.
3. **Reduce Lock Duration**: Move preparation work (JSON parsing, auth check) **outside** the synchronized block.
4. **Use Atomic / LongAdder**: Replace locks with CAS operations where possible.

### 3. ðŸ”„ Design Flow (LLD)
```mermaid
graph TD
    Global[Global Lock] -->|Inefficient| Blocked[All threads wait]
    Stripped[Lock Striping] -->|Efficient| L1[Bucket 1]
    Stripped --> L2[Bucket 2]
    Stripped --> L3[Bucket 3]
```
By partitioning the resource, we allow 16 threads to work in parallel instead of 1.

---
[⬅️ Back to Index](../../README.md)
