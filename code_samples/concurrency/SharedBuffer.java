package interview_guide.code_samples.concurrency;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * CONCURRENCY: Custom Blocking Queue (Producer-Consumer)
 * Demonstrates: Locks, Conditions, and Thread Coordination.
 */
public class SharedBuffer<T> {
    private final Queue<T> queue = new LinkedList<>();
    private final int capacity;
    private final Lock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    public SharedBuffer(int capacity) {
        this.capacity = capacity;
    }

    public void produce(T item) throws InterruptedException {
        lock.lock();
        try {
            while (queue.size() == capacity) {
                System.out.println("Buffer Full. Producer is waiting...");
                notFull.await(); // releases lock and waits
            }
            queue.add(item);
            System.out.println("Produced: " + item);
            notEmpty.signalAll(); // notify consumers
        } finally {
            lock.unlock();
        }
    }

    public T consume() throws InterruptedException {
        lock.lock();
        try {
            while (queue.isEmpty()) {
                System.out.println("Buffer Empty. Consumer is waiting...");
                notEmpty.await();
            }
            T item = queue.poll();
            System.out.println("Consumed: " + item);
            notFull.signalAll(); // notify producers
            return item;
        } finally {
            lock.unlock();
        }
    }
}

class ConcurrencyDemo {
    public static void main(String[] args) {
        SharedBuffer<Integer> buffer = new SharedBuffer<>(5);

        // Producer Thread
        new Thread(() -> {
            try {
                for (int i = 0; i < 10; i++) {
                    buffer.produce(i);
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }).start();

        // Consumer Thread
        new Thread(() -> {
            try {
                for (int i = 0; i < 10; i++) {
                    buffer.consume();
                    Thread.sleep(300); // Slower consumer
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }).start();
    }
}
