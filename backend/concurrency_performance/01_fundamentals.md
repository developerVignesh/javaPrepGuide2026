[⬅️ Back to Index](../../README.md)

# Set 8: Concurrency & Performance
## Batch 73: Concurrency Fundamentals (Questions 1-10)

---

## 1. What is concurrency vs parallelism?

### 1. ðŸ“Œ Definition & Concept
- **Concurrency**: Dealing with multiple things at once. It's about **Structure**. A system can be concurrent on a single core by interleaving tasks (Context Switching).
- **Parallelism**: Doing multiple things at once. It's about **Execution**. It requires multiple cores/processors running tasks simultaneously.

### 2. ðŸ” Where it is used
- **Concurrency**: Responsive UIs, Web servers handling thousands of connections (even on single CPU).
- **Parallelism**: Data processing, Matrix multiplication, Scientific simulations.

### 3. ðŸ—ï¸ Internal Working
- **Concurrency**: The CPU scheduler gives small time slices to each thread. Thread A runs for 10ms, then Thread B, then A again.
- **Parallelism**: Thread A runs on Core 0, while Thread B runs on Core 1 at the exact same physical time.

### 4. ðŸ”„ Real-world Use Case
Imagine a Coffee Shop:
- **Concurrency**: One barista taking an order, then starting the milk steamer, then taking another order while the milk steams. (One person multitasking).
- **Parallelism**: Two baristas, each handling one customer separately. (Two people working simultaneously).

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Thinking that "threads = parallelism". On a single-core machine, threads only provide concurrency.
- **Mistake**: Assuming parallelism is always faster. The overhead of coordinating parallel tasks can sometimes be higher than running them sequentially.

---

## 2. What is a race condition? Give a real-world example.

### 1. ðŸ“Œ Definition & Concept
A race condition occurs when two or more threads access shared data and try to change it at the same time. The final result depends on the **timing/order** of thread execution.

### 2. ðŸ” Where it is used
Race conditions are bugs, not features. They appear in any multi-threaded environment where mutable state is shared without synchronization.

### 3. ðŸ—ï¸ Internal Working
1. Thread A reads value `X = 10`.
2. Thread B reads value `X = 10`.
3. Thread A increments `X` to 11 and writes it back.
4. Thread B increments `X` to 11 and writes it back (overwriting A's update).
**Result**: X is 11, should have been 12. This is a "Lost Update."

### 4. ðŸ”„ Real-world Use Case
**Banking Withdrawal**:
- User A and User B (Joint Account) withdraw $100 simultaneously from two ATMs.
- Both check balance: $150.
- Both ATMs approve the withdrawal.
- Final balance set to $50 (instead of -$50 or being blocked).

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Thinking that "volatile" prevents race conditions. `volatile` only ensures visibility; it doesn't make operations atomic.
- **Mistake**: Thinking that code that works on a local machine won't have race conditions in production (Order of execution is non-deterministic).

---

## 3. What is thread safety?

### 1. ðŸ“Œ Definition & Concept
Thread safety is a property of a piece of code (class, method, or variable) that guarantees it will behave correctly (maintain its invariants) when accessed by multiple threads simultaneously.

### 2. ðŸ” Where it is used
Everywhere in backend systems: Servlets, Controllers, Global Caches, Shared Pools.

### 3. ðŸ—ï¸ Internal Working
A class is thread-safe if it uses:
- **Immutability**: Data that doesn't change can't have race conditions.
- **Synchronization**: Using locks (`synchronized`, `ReentrantLock`) to allow only one thread at a time.
- **Atomic Variables**: Hardware-level CAS (Compare-And-Swap) operations.
- **Thread Local Storage**: Giving each thread its own copy of the data.

### 4. ðŸ”„ Real-world Use Case
**ConcurrentHashMap**: Multiple threads can put/get values without corrupting the internal bucket structure. Unlike `HashMap`, it doesn't throw `ConcurrentModificationException` easily or hang in infinite loops.

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Using a thread-safe collection (like `Vector`) but performing non-thread-safe logic (Check-then-Act).
- **Mistake**: Over-synchronizing, which leads to deadlocks or poor performance.

---

## 4. What makes a class thread-safe?

### 1. ðŸ“Œ Definition & Concept
A class is thread-safe if it protects its internal state such that no matter how many threads call its methods, the state remains valid and consistent.

### 2. ðŸ” Where it is used
Designing reliable services and utility classes.

### 3. ðŸ—ï¸ Internal Working
1. **Statelessness**: A class with no instance variables is inherently thread-safe (e.g., most Spring @Services).
2. **Immutable State**: Final fields that are initialized once.
3. **Thread-Safe Delegates**: Using `AtomicLong` or `ConcurrentHashMap` to store shared state.
4. **Guarded State**: Encapsulating private fields and accessing them only via `synchronized` methods/blocks.

### 4. ðŸ”„ Real-world Use Case
`java.util.concurrent.atomic.AtomicInteger`: It uses volatile for visibility and CAS for atomic increment, making the class thread-safe without explicit heavy locks.

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Exposing a reference to a mutable field (Escape). Even if the getter is synchronized, returning the internal list allows the caller to modify it.
- **Mistake**: Assuming a class is thread-safe just because it uses `volatile`.

---

## 5. What is shared mutable state and why is it dangerous?

### 1. ðŸ“Œ Definition & Concept
- **Shared**: Accessible by more than one thread.
- **Mutable**: Its value can change after creation.
- **State**: The data stored in fields/memory.

### 2. ðŸ” Where it is used
It's the "Root of all Evil" in concurrency. Most concurrency bugs are caused by shared mutable state.

### 3. ðŸ—ï¸ Internal Working
Threads have local caches (L1/L2). When a variable is shared and mutable, Thread A might see an old value in its cache while Thread B has already updated it in main memory. This leads to **Visibility** and **Atomicity** issues.

### 4. ðŸ”„ Real-world Use Case
A global counter or a singleton configuration object whose values change at runtime. If not handled correctly, different threads will see different configurations, leading to inconsistent system behavior.

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Not identifying what part of the state is actually shared.
- **Architect's Advice**: **Avoid mutation.** If you can handle state as a series of immutable events (Event Sourcing), concurrency problems disappear.

---

## 6. What is a critical section?

### 1. ðŸ“Œ Definition & Concept
A critical section is a segment of code that accesses a shared resource (data, file, port) and must not be executed by more than one thread at a time to prevent inconsistent results.

### 2. ðŸ” Where it is used
Found inside locks, synchronized blocks, or database transactions.

### 3. ðŸ—ï¸ Internal Working
The system uses a **Mutual Exclusion (Mutex)** mechanism. When Thread A enters the critical section, it acquires a "Token/Lock." Any other thread trying to enter is blocked (suspended) by the OS until Thread A releases the token.

### 4. ðŸ”„ Real-world Use Case
Updating a user's loyalty points in a database.
```java
synchronized(this) { // Entry of critical section
    int points = db.getPoints(userId);
    db.setPoints(userId, points + newPoints);
} // Exit of critical section
```

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Making the critical section too large. This reduces system throughput (Amdahl's Law).
- **Mistake**: Performing I/O or network calls inside a critical section, which keeps other threads blocked for a long time.

---

## 7. What is context switching and its cost?

### 1. ðŸ“Œ Definition & Concept
Context switching is the process of the OS kernel saving the state (registers, stack pointer, program counter) of a running thread and loading the state of another thread.

### 2. ðŸ” Where it is used
Whenever you have more threads than CPU cores.

### 3. ðŸ—ï¸ Internal Working
1. **Save context**: CPU registers and state of Thread 1 are saved to a Thread Control Block (TCB).
2. **Switch to Kernel mode**: Handle scheduling.
3. **Load context**: TCB of Thread 2 is loaded into registers.
4. **Resume**: CPU starts executing Thread 2.

### 4. ðŸ”„ Real-world Use Case
If you use 1000 threads for 1000 incoming requests on a 4-core machine, the CPU spends more time **switching** between threads than actually **working** on the requests. This leads to "Thrashing."

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Thinking "more threads = more performance."
- **Performance Tip**: For CPU-bound tasks, the number of threads should be close to the number of CPU cores to minimize context switching.

---

## 8. What is thread starvation?

### 1. ðŸ“Œ Definition & Concept
Starvation occurs when a thread is perpetually denied access to resources (usually CPU time or a Lock) because other "greedy" threads or higher-priority threads are always favored.

### 2. ðŸ” Where it is used
Priority-based scheduling and unfair locking mechanisms.

### 3. ðŸ—ï¸ Internal Working
If you use a non-fair lock, and many threads are constantly trying to acquire it, some threads might "lose" the race every single time and never get to run, even if they've been waiting for hours.

### 4. ðŸ”„ Real-world Use Case
A low-priority background logging thread that never gets CPU time because the high-priority API threads are 100% busy. The logs stay buffered in memory and might eventually cause OOM.

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Using `Thread.setPriority()` excessively.
- **Solution**: Use **Fair Locks** (`new ReentrantLock(true)`) which ensures a "First-In, First-Out" (FIFO) granting of access.

---

## 9. What is livelock vs deadlock?

### 1. ðŸ“Œ Definition & Concept
- **Deadlock**: Two or more threads are blocked forever, each waiting for a resource held by the other. (Stale-mate).
- **Livelock**: Threads are not blocked, but they are so busy responding to each other's actions that they never make progress. (Endless dance).

### 2. ðŸ” Where it is used
Complex multi-resource locking scenarios.

### 3. ðŸ—ï¸ Internal Working
- **Deadlock**: T1 has Lock A, waits for Lock B. T2 has Lock B, waits for Lock A. Neither proceeds.
- **Livelock**: T1 moves left to let T2 pass. T2 moves right to let T1 pass. They both block each other again, move again, repeat forever.

### 4. ðŸ”„ Real-world Use Case
**Livelock**: Two microservices detecting a "Failure" and both "Retrying" with the exact same logic, causing a collision, then both "Backing off" for the same duration, then colliding again.

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Not using timeouts (`tryLock`) for complex operations.
- **Rule**: Always acquire locks in the **exact same order** across all threads to prevent deadlock.

---

## 10. What is fairness in thread scheduling?

### 1. ðŸ“Œ Definition & Concept
Fairness is a policy where threads are granted access to a resource in the order they requested it (FIFO). 

### 2. ðŸ” Where it is used
Queuing systems and Lock implementations.

### 3. ðŸ—ï¸ Internal Working
- **Unfair Lock (Default)**: When a lock is released, a "barging" thread that just arrived might snatch the lock before the thread that has been waiting for 5 minutes.
- **Fair Lock**: The lock manager maintains a queue. The lock is only given to the thread at the head of the queue.

### 4. ðŸ”„ Real-world Use Case
In a high-contention database connection pool, "Fairness" prevents some application threads from timing out while others get connections repeatedly.

### 5. âš–ï¸ Common Mistakes
- **Mistake**: Enabling fairness for everything. **Fair locks are significantly slower** because they require extra bookkeeping and prevent "Barging" (which is efficient for throughput).
- **Best Practice**: Only use fair locks if you have an explicit requirement to avoid starvation.

---
[⬅️ Back to Index](../../README.md)
