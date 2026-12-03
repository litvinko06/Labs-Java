package com.company.ring;

/**
 * Потокобезпечний кільцевий буфер.
 *
 * Буфер — це зв'язний список, замкнений у кільце. Він має два індекси:
 * головний (head) і кінцевий (tail). Додавання записує значення у вузол tail
 * і зсуває tail на наступний вузол; видобування читає вузол head і зсуває head.
 * Оскільки список замкнений, після останнього вузла індекс сам переходить на перший.
 *
 * head == tail означає порожній буфер. Щоб відрізнити повний буфер від порожнього,
 * у кільці на один вузол більше, ніж місткість: буфер повний, коли наступний
 * після tail вузол — це head.
 *
 * Синхронізація — монітор об'єкта (synchronized) і wait/notifyAll:
 * потік, що видобуває з порожнього буфера, чекає появи даних;
 * потік, що додає в повний буфер, чекає появи місця.
 */
public class RingBuffer<T> {

    private static final class Node<T> {
        T value;
        Node<T> next;
    }

    private final int capacity;
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public RingBuffer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Місткість має бути не менше 1: " + capacity);
        }
        this.capacity = capacity;
        // будуємо кільце з capacity + 1 вузлів
        Node<T> first = new Node<>();
        Node<T> current = first;
        for (int i = 0; i < capacity; i++) {
            current.next = new Node<>();
            current = current.next;
        }
        current.next = first;              // замикаємо список у кільце
        head = first;
        tail = first;
    }

    /** Додає елемент; якщо буфер повний — чекає, поки звільниться місце. */
    public synchronized void put(T value) throws InterruptedException {
        if (value == null) {
            throw new IllegalArgumentException("Буфер не зберігає null");
        }
        while (tail.next == head) {        // повний; while, а не if — захист від хибних пробуджень
            wait();
        }
        tail.value = value;
        tail = tail.next;
        size++;
        notifyAll();                       // будимо потоки, що чекають на дані
    }

    /** Видобуває елемент; якщо буфер порожній — чекає, поки з'являться дані. */
    public synchronized T take() throws InterruptedException {
        while (head == tail) {             // порожній
            wait();
        }
        T value = head.value;
        head.value = null;                 // не тримаємо зайве посилання
        head = head.next;
        size--;
        notifyAll();                       // будимо потоки, що чекають на місце
        return value;
    }

    public synchronized int size() {
        return size;
    }

    public synchronized boolean isEmpty() {
        return head == tail;
    }

    public synchronized boolean isFull() {
        return tail.next == head;
    }

    public int capacity() {
        return capacity;
    }
}
