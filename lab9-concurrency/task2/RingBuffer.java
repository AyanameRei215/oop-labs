import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Потокобезпечний кільцевий буфер на основі зв'язного списку, замкненого в кільце.
 * head — наступний елемент для читання, tail — місце для наступного запису.
 * head == tail означає порожній буфер, tail.next == head — повний
 * (один вузол завжди лишається вільним, тому в кільці capacity + 1 вузлів).
 */
public class RingBuffer<T> {

    private static class Node<T> {
        T value;
        Node<T> next;
    }

    private Node<T> head;
    private Node<T> tail;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();

    public RingBuffer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be >= 1");
        }
        Node<T> first = new Node<>();
        Node<T> current = first;
        for (int i = 0; i < capacity; i++) {
            current.next = new Node<>();
            current = current.next;
        }
        current.next = first; // замикаємо кільце
        head = first;
        tail = first;
    }

    /** Додає елемент; якщо буфер повний, чекає появи вільного місця. */
    public void put(T value) throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (tail.next == head) {
                notFull.await();
            }
            tail.value = value;
            tail = tail.next;
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    /** Видобуває елемент; якщо буфер порожній, чекає появи даних. */
    public T take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (head == tail) {
                notEmpty.await();
            }
            T value = head.value;
            head.value = null;
            head = head.next;
            notFull.signal();
            return value;
        } finally {
            lock.unlock();
        }
    }
}
