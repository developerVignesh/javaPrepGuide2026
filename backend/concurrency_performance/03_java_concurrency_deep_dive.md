[⬅️ Back to Index](../../README.md)

# Set 8: Concurrency & Performance
## Batch 75: Java Concurrency Deep Dive (Questions 21-30)

---

## 21. What is `synchronized` and how does it work internally?

### 1. ðŸ“Œ Definition & Concept
`synchronized` is a keyword in Java used to provide **Mutual Exclusion**. It ensures that only one thread can execute a block of code or a method at a time, locked on a specific object.

### 2. ðŸ” Where it is used
To protect shared mutable state in legacy code, simple singleton patterns, or where high-level abstractions are not needed.

### 3. ðŸ—ï¸ Internal Working
- **Monitor**: Every object in Java is associated with a **Monitor (Lock)**. 
- **bytecode**: When a thread enters a synchronized block, the JVM uses the `monitorenter` instruction. When it exits, it uses `monitorexit`.
- **Lock Escalation (JVM Optimization)**:
    1. **Biased Locking**: If only one thread ever uses the lock, the JVM "biases" it to that thread (zero cost).
    2. **Lightweight Locking**: If a second thread tries, the JVM uses CAS to acquire the lock without OS involvement.
    3. **Heavyweight Locking**: If contention continues, the thread is "Inflated" to a full OS-level mutex, and the thread is suspended (Expensive).

### 4. ðŸ”„ Real-world Use Case
A thread-safe counter inside a listener:
```java
public synchronized void increment() {
    this.count++;
}
```

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Synchronizing on a `String` or `Integer` literal (they are interned and can cause global deadlocks).
- **Mistake**: Forgetting that `synchronized` also provides **Memory Visibility**â€”all changes made before the lock release are visible to the next thread that acquires it.

---

## 22. What is intrinsic lock?

### 1. ðŸ“Œ Definition & Concept
The intrinsic lock (also called a **Monitor Lock**) is the built-in locking mechanism that exists in every Java object. 

### 2. ðŸ” Where it is used
It's the mechanism behind the `synchronized` keyword.

### 3. ðŸ—ï¸ Internal Working
- When you use `synchronized(obj)`, you are acquiring the intrinsic lock of `obj`.
- When you use a synchronized instance method, you acquire the lock of `this`.
- When you use a synchronized static method, you acquire the lock of the `Class` object.
- **Reentrancy**: Intrinsic locks are **Reentrant**. If a thread already holds the lock, it can acquire it again (e.g., calling another synchronized method on the same object) without deadlocking itself.

### 4. ðŸ”„ Real-world Use Case
Inheritance hierarchy where a subclass calls `super.method()` where both are synchronized on the same object. Without reentrancy, the thread would block itself forever.

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Thinking that different objects share a lock. `synchronized` on `new Object()` creates a unique lock every time, which provides no protection across threads.

---

## 23. What is `ReentrantLock` and why use it?

### 1. ðŸ“Œ Definition & Concept
`ReentrantLock` is a class in `java.util.concurrent.locks` that provides the same basic behavior as `synchronized` but with much more flexibility and control.

### 2. ðŸ” Where it is used
High-concurrency systems where you need features like fair-ordering, timeouts, or the ability to interrupt a thread waiting for a lock.

### 3. ðŸ—ï¸ Internal Working
- It is built on top of **AbstractQueuedSynchronizer (AQS)**.
- It uses an `AtomicInteger` (state) and a doubly-linked queue to manage waiting threads.
- Unlike `synchronized`, you must explicitly call `lock()` and `unlock()`.

### 4. ðŸ”„ Real-world Use Case
**tryLock with Timeout**:
```java
if (lock.tryLock(5, TimeUnit.SECONDS)) {
    try {
        // Do work
    } finally {
        lock.unlock();
    }
} else {
    // Handle timeout - don't wait forever!
}
```

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Forgetting to call `unlock()` in a `finally` block. This leads to permanent deadlocks.
- **Mistake**: Using a new `ReentrantLock` local variable inside a method (it won't protect anything across threads).

---

## 24. Difference between `synchronized` and `Lock`?

### 1. ðŸ“Œ Definition & Concept
`synchronized` is a managed language feature; `Lock` (ReentrantLock) is a programmatic class.

### 2. ðŸ—ï¸ Comparison Matrix
| Feature | `synchronized` | `Lock` (ReentrantLock) |
| :--- | :--- | :--- |
| **Flexibility** | Rigid block structure | Can span across methods |
| **Timeout/Try** | Not possible | supported via `tryLock()` |
| **Fairness** | Unfair only | Optional Fairness (FIFO) |
| **Interruption** | Can't be interrupted | `lockInterruptibly()` |
| **Wait/Notify** | One queue per object | Multiple `Condition` objects |
| **Boilerplate** | Low | High (Need try/finally) |

### 3. ðŸ”„ Selection Criteria
- Use `synchronized` for simple, block-scoped locking.
- Use `Lock` if you need timeouts, multiple wait-conditions, or fairness.

### 4. âš–ï¸ Common Mistakes
- **Senior Tip**: Don't use `Lock` just because it's "modern." JVM optimizations (Lock Elision/Coarsening) are often better for `synchronized`.

---

## 25. What is `volatile` and what problem does it solve?

### 1. ðŸ“Œ Definition & Concept
The `volatile` keyword ensures that a variable's value is always read from and written to **Main Memory**, bypassing CPU caches.

### 2. ðŸ” Where it is used
Flag-based signaling (e.g., `isRunning`) or for "Double-Checked Locking."

### 3. ðŸ—ï¸ Internal Working
- **Memory Visibility**: Every write to a volatile variable is immediately flushed to RAM.
- **Instruction Reordering**: The JVM is prohibited from reordering code around a volatile field (it inserts Memory Barriers).
- **Limitation**: It does **NOT** provide atomicity. It cannot make `count++` thread-safe.

### 4. ðŸ”„ Real-world Use Case
**Shutdown Hook**:
```java
volatile boolean running = true;
public void stop() { running = false; }
// Loop in another thread:
while(running) { ... } // Guaranteed to stop immediately when run sets to false
```

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Using `volatile` for counters (`i++`). This is a read-modify-write operation; volatile only makes the "read" and "write" parts visible, not the whole sequence atomic.

---

## 26. What is happens-before relationship?

### 1. ðŸ“Œ Definition & Concept
The "happens-before" (HB) relationship is the core of the **Java Memory Model**. It defines the rules that guarantee when a memory write by one thread is guaranteed to be visible to another thread.

### 2. ðŸ” Where it is used
Architecture level reasoning about thread safety.

### 3. ðŸ—ï¸ Basic Rules
1. **Program Order**: Each action in a thread HB every action that comes after it in that thread.
2. **Monitor Lock**: Releasing a lock HB every subsequent acquisition of that same lock.
3. **Volatile Variable**: A write to a volatile field HB every subsequent read of that same field.
4. **Thread Start**: `thread.start()` HB every action in the started thread.
5. **Thread Join**: Every action in a thread HB the successful return from `thread.join()`.

### 4. ðŸ”„ Real-world Use Case
If Thread A writes to a regular `int X` and then writes to a `volatile boolean ready`, when Thread B reads `ready == true`, it is guaranteed to see the updated value of `X`.

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Assuming that time-based order (T1 ran before T2) equals "happens-before." It doesn't. Without a specific HB edge (like a lock or volatile), T2 might never see T1's changes.

---

## 27. What is memory visibility issue?

### 1. ðŸ“Œ Definition & Concept
A visibility issue occurs when a thread modifies a variable, but other threads continue to see the old (cached) value in their local CPU registers or L1/L2 caches.

### 2. ðŸ” Where it is used
Multi-core systems where each core has its own private cache.

### 3. ðŸ—ï¸ Internal Working
CPU 1 updates its local copy of `sharedFlag` to `true`. Main memory still has `false`. CPU 2 reads from Main Memory (or its own stale cache) and sees `false`, leading to an infinite loop or incorrect logic.

### 4. ðŸ”„ Real-world Use Case
A "Liveness failure" where a background task keeps running even after the UI thread calls `stop()`, because the background task's core hasn't refreshed its cache with the modified `stop` flag.

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Thinking that "threads share heap" means they share values instantly. Sharing the address space doesn't mean sharing the cache line value immediately.

---

## 28. What is atomicity vs visibility vs ordering?

### 1. ðŸ“Œ Definition & Concept
These are the **Three Pillars of Concurrency**:
- **Visibility**: Can I see the latest value modified by another thread? (Solved by `volatile`, `synchronized`).
- **Atomicity**: Can I perform a multi-step operation as a single unit? (Solved by `synchronized`, `Atomic*`).
- **Ordering**: Can the JVM/CPU reorder my instructions for optimization? (Solved by memory barriers / `volatile`).

### 2. ðŸ—ï¸ Comparison
| Concept | Problem | Solution |
| :--- | :--- | :--- |
| **Visibility** | Stale data in cache | `volatile` |
| **Atomicity** | Race condition on `i++` | `synchronized` / CAS |
| **Ordering** | "Partial" objects visible | `final`, `volatile` |

### 3. ðŸ”„ Real-world Use Case
In a `Singleton` with double-checked locking, we need all three. `synchronized` provides atomicity, and `volatile` on the instance field provides visibility and prevents ordering issues (avoiding a thread seeing a half-constructed object).

---

## 29. What is `AtomicInteger` and when should you use it?

### 1. ðŸ“Œ Definition & Concept
A class that provides a way to perform atomic operations on a single `int` value without using locks.

### 2. ðŸ” Where it is used
Counters, Sequencers, or for implementing high-performance concurrent algorithms.

### 3. ðŸ—ï¸ Internal Working
- It uses **Unsafe.compareAndSwapInt** (CAS).
- It doesn't block the thread. If the update fails (because another thread changed the value), it simply loops and tries again (Spin-lock approach).
- It is much more efficient than `synchronized` for low to moderate contention.

### 4. ðŸ”„ Real-world Use Case
A request counter in a web server:
```java
AtomicInteger requestCounter = new AtomicInteger(0);
public void handle() {
    requestCounter.incrementAndGet(); // Thread-safe and very fast
}
```

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Thinking that multiple calls to an atomic object are atomic together.
`if (atom.get() > 10) { atom.set(0); }` is **NOT** thread-safe. Use `atom.compareAndSet()` or `updateAndGet()` instead.

---

## 30. What is CAS (Compare-And-Set)?

### 1. ðŸ“Œ Definition & Concept
CAS is a hardware-level instruction (supported by CPUs like Intel x86) that allows updating a value **only if it matches the expected current value.**

### 2. ðŸ” Where it is used
Foundations of all modern non-blocking data structures (ConcurrentHashMap, AtomicInteger, etc.).

### 3. ðŸ—ï¸ Internal Working
The CPU is given three parameters: `Memory Location`, `Expected Value`, `New Value`.
- If `Memory == Expected`, then `Memory = New` (Success).
- Else, do nothing (Fail).
The entire operation is performed at the electrical level as a **single, uninterruptible clock cycle.**

### 4. ðŸ”„ Real-world Use Case
Implementing a "Lock-free" stack. To push a value, you read the `head`, create `newNode`, and try `CAS(head, expectedOldHead, newNode)`. If someone else pushed first, your `expectedOldHead` won't match, you fail, read the new head, and try again.

### 5. âš–ï¸ Common Mistakes
- **ABA Problem**: If the value was A, changed to B, and then back to A. CAS thinks nothing changed. This can corrupt linked-node structures (Solution: Use `AtomicStampedReference`).
- **High CPU usage**: Under extremely high contention, CAS "spin loops" can waste a lot of CPU cycles retrying.

---
[⬅️ Back to Index](../../README.md)
