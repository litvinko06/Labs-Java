import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.RandomAccess;

/**
 * Hard Task: власні колекції без використання аналогічних класів Java.
 *
 *  1) Інтерфейс MyList і його реалізації MyArrayList (RandomAccess) та MyLinkedList.
 *  2) MyLinkedHashSet — множина, що зберігає порядок додавання.
 *  3) MyCache — кеш (заборона null, expiry за часом життя, eviction за LRU).
 *
 * Запуск:
 *   javac -encoding UTF-8 Main.java
 *   java Main
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("===== 1. MyArrayList =====");
        testList(new MyArrayList());
        System.out.println("MyArrayList instanceof RandomAccess: "
                + (new MyArrayList() instanceof RandomAccess));

        System.out.println();
        System.out.println("===== 1. MyLinkedList =====");
        testList(new MyLinkedList());
        System.out.println("MyLinkedList instanceof RandomAccess: "
                + (((Object) new MyLinkedList()) instanceof RandomAccess));

        System.out.println();
        System.out.println("===== 2. MyLinkedHashSet =====");
        testSet();

        System.out.println();
        System.out.println("===== 3. MyCache =====");
        testCache();
    }

    private static void testList(MyList list) {
        list.add("A");
        list.add("B");
        list.add("D");
        System.out.println("add(A), add(B), add(D):         " + list);

        list.add(2, "C");
        System.out.println("add(2, C):                      " + list);

        list.addAll(new Object[]{"E", "F"});
        System.out.println("addAll([E, F]):                 " + list);

        list.addAll(0, new Object[]{"X", "Y"});
        System.out.println("addAll(0, [X, Y]):              " + list);

        System.out.println("get(3):                         " + list.get(3));

        Object removed = list.remove(0);
        System.out.println("remove(0) -> " + removed + ":                 " + list);

        list.set(0, "Z");
        System.out.println("set(0, Z):                      " + list);

        System.out.println("indexOf(D) = " + list.indexOf("D")
                + ", indexOf(Q) = " + list.indexOf("Q"));
        System.out.println("size() = " + list.size());

        Object[] arr = list.toArray();
        System.out.println("toArray().length = " + arr.length + ", toArray()[1] = " + arr[1]);

        try {
            list.get(100);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("get(100) -> IndexOutOfBoundsException: " + e.getMessage());
        }

        // перевірка розширення внутрішнього масиву / великої кількості вузлів
        for (int i = 0; i < 1000; i++) list.add(i);
        System.out.println("після додавання ще 1000 елементів size() = " + list.size()
                + ", get(" + (list.size() - 1) + ") = " + list.get(list.size() - 1));
    }

    private static void testSet() {
        MyLinkedHashSet<String> set = new MyLinkedHashSet<>();
        System.out.println("add(banana): " + set.add("banana"));
        System.out.println("add(apple):  " + set.add("apple"));
        System.out.println("add(cherry): " + set.add("cherry"));
        System.out.println("add(apple) ще раз: " + set.add("apple") + " (дублікат не додається)");
        set.add(null);
        System.out.println("Множина (порядок додавання збережено): " + set);

        System.out.println("contains(cherry) = " + set.contains("cherry")
                + ", contains(kiwi) = " + set.contains("kiwi"));

        System.out.println("remove(apple) = " + set.remove("apple") + " -> " + set);
        set.add("apple");
        System.out.println("add(apple) знову, він стає в кінець: " + set);

        for (int i = 0; i < 100; i++) set.add("item" + i);
        System.out.println("після додавання 100 елементів (перехешування) size() = " + set.size()
                + ", contains(item77) = " + set.contains("item77"));

        System.out.print("Перші 5 елементів через for-each: ");
        int k = 0;
        for (String s : set) {
            if (k++ == 5) break;
            System.out.print(s + " ");
        }
        System.out.println();
    }

    private static void testCache() throws InterruptedException {
        // кеш на 3 записи, кожен живе 500 мс
        MyCache<String, Integer> cache = new MyCache<>(3, 500);

        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        System.out.println("put one, two, three: " + cache);

        cache.get("one"); // "one" стає нещодавно використаним
        cache.put("four", 4); // кеш переповнено: витісняється найдавніше використаний ("two")
        System.out.println("get(one), put(four):  " + cache);
        System.out.println("get(two) = " + cache.get("two") + " (запис витіснено, eviction)");

        System.out.println("Очікуємо 600 мс...");
        Thread.sleep(600);
        System.out.println("get(one) = " + cache.get("one") + " (термін дії минув, expiry)");
        System.out.println("size() = " + cache.size());

        try {
            cache.put(null, 1);
        } catch (NullPointerException e) {
            System.out.println("put(null, 1) -> NullPointerException: " + e.getMessage());
        }
        try {
            cache.put("x", null);
        } catch (NullPointerException e) {
            System.out.println("put(x, null) -> NullPointerException: " + e.getMessage());
        }
        try {
            cache.get(null);
        } catch (NullPointerException e) {
            System.out.println("get(null) -> NullPointerException: " + e.getMessage());
        }

        System.out.println();
        System.out.println("Відмінність кешу від Map:");
        System.out.println(" - як і в Map, значення зберігаються за ключем, один ключ -> одне значення,");
        System.out.println("   рівність ключів визначається через equals() і hashCode();");
        System.out.println(" - на відміну від Map, ключі та значення не можуть бути null (NullPointerException);");
        System.out.println(" - записи мають термін дії і зникають після нього (expiry);");
        System.out.println(" - кеш обмежений за розміром і при переповненні сам видаляє записи (eviction, тут LRU).");
    }
}

// ======================================================================
// 1) Інтерфейс MyList
// ======================================================================

interface MyList {

    /** Додає елемент у кінець списку. */
    void add(Object e);

    /** Додає елемент у вказане місце списку. */
    void add(int index, Object element);

    /** Додає масив елементів у кінець списку. */
    void addAll(Object[] c);

    /** Додає масив елементів у вказане місце списку. */
    void addAll(int index, Object[] c);

    /** Повертає елемент за індексом. */
    Object get(int index);

    /** Видаляє елемент за індексом і повертає його. */
    Object remove(int index);

    /** Змінює значення елемента. */
    void set(int index, Object element);

    /** Пошук індексу за значенням елемента; -1, якщо елемента немає. */
    int indexOf(Object o);

    /** Розмір списку. */
    int size();

    /** Перетворює список у масив об'єктів. */
    Object[] toArray();
}

// ======================================================================
// 1) MyArrayList — список на основі масиву
// ======================================================================

/**
 * Список на основі масиву, що автоматично збільшується.
 * Реалізує маркерний інтерфейс RandomAccess: доступ за індексом за O(1).
 */
class MyArrayList implements MyList, RandomAccess {

    private static final int DEFAULT_CAPACITY = 10;

    private Object[] data;
    private int size;

    public MyArrayList() {
        this(DEFAULT_CAPACITY);
    }

    public MyArrayList(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Від'ємна місткість: " + initialCapacity);
        }
        data = new Object[Math.max(initialCapacity, 1)];
    }

    @Override
    public void add(Object e) {
        ensureCapacity(size + 1);
        data[size++] = e;
    }

    @Override
    public void add(int index, Object element) {
        checkIndexForAdd(index);
        ensureCapacity(size + 1);
        // зсуваємо хвіст на одну позицію праворуч
        System.arraycopy(data, index, data, index + 1, size - index);
        data[index] = element;
        size++;
    }

    @Override
    public void addAll(Object[] c) {
        addAll(size, c);
    }

    @Override
    public void addAll(int index, Object[] c) {
        checkIndexForAdd(index);
        if (c == null) {
            throw new NullPointerException("Масив не може бути null");
        }
        int n = c.length;
        if (n == 0) {
            return;
        }
        ensureCapacity(size + n);
        System.arraycopy(data, index, data, index + n, size - index);
        System.arraycopy(c, 0, data, index, n);
        size += n;
    }

    @Override
    public Object get(int index) {
        checkIndex(index);
        return data[index];
    }

    @Override
    public Object remove(int index) {
        checkIndex(index);
        Object old = data[index];
        int moved = size - index - 1;
        if (moved > 0) {
            System.arraycopy(data, index + 1, data, index, moved);
        }
        data[--size] = null; // не тримаємо зайве посилання (допомога GC)
        return old;
    }

    @Override
    public void set(int index, Object element) {
        checkIndex(index);
        data[index] = element;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if (o == null ? data[i] == null : o.equals(data[i])) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        System.arraycopy(data, 0, result, 0, size);
        return result;
    }

    /** Збільшує внутрішній масив у 1,5 раза, якщо місця не вистачає. */
    private void ensureCapacity(int minCapacity) {
        if (minCapacity > data.length) {
            int newCapacity = Math.max(data.length + (data.length >> 1), minCapacity);
            Object[] newData = new Object[newCapacity];
            System.arraycopy(data, 0, newData, 0, size);
            data = newData;
        }
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    private void checkIndexForAdd(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        int limit = Math.min(size, 20);
        for (int i = 0; i < limit; i++) {
            if (i > 0) sb.append(", ");
            sb.append(data[i]);
        }
        if (size > limit) sb.append(", ...");
        return sb.append(']').toString();
    }
}

// ======================================================================
// 1) MyLinkedList — двозв'язний список
// ======================================================================

/**
 * Двозв'язний список: кожен вузол зберігає посилання
 * на попередній і наступний вузли.
 */
class MyLinkedList implements MyList {

    private static class Node {
        Object item;
        Node prev;
        Node next;

        Node(Node prev, Object item, Node next) {
            this.prev = prev;
            this.item = item;
            this.next = next;
        }
    }

    private Node first;
    private Node last;
    private int size;

    @Override
    public void add(Object e) {
        linkLast(e);
    }

    @Override
    public void add(int index, Object element) {
        checkIndexForAdd(index);
        if (index == size) {
            linkLast(element);
        } else {
            linkBefore(element, node(index));
        }
    }

    @Override
    public void addAll(Object[] c) {
        addAll(size, c);
    }

    @Override
    public void addAll(int index, Object[] c) {
        checkIndexForAdd(index);
        if (c == null) {
            throw new NullPointerException("Масив не може бути null");
        }
        if (c.length == 0) {
            return;
        }
        // succ — вузол, перед яким вставляємо; pred — його попередник
        Node succ = (index == size) ? null : node(index);
        Node pred = (succ == null) ? last : succ.prev;

        for (Object o : c) {
            Node newNode = new Node(pred, o, null);
            if (pred == null) {
                first = newNode;
            } else {
                pred.next = newNode;
            }
            pred = newNode;
        }

        if (succ == null) {
            last = pred;
        } else {
            pred.next = succ;
            succ.prev = pred;
        }
        size += c.length;
    }

    @Override
    public Object get(int index) {
        checkIndex(index);
        return node(index).item;
    }

    @Override
    public Object remove(int index) {
        checkIndex(index);
        return unlink(node(index));
    }

    @Override
    public void set(int index, Object element) {
        checkIndex(index);
        node(index).item = element;
    }

    @Override
    public int indexOf(Object o) {
        int i = 0;
        for (Node x = first; x != null; x = x.next, i++) {
            if (o == null ? x.item == null : o.equals(x.item)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node x = first; x != null; x = x.next) {
            result[i++] = x.item;
        }
        return result;
    }

    private void linkLast(Object e) {
        Node l = last;
        Node newNode = new Node(l, e, null);
        last = newNode;
        if (l == null) {
            first = newNode;
        } else {
            l.next = newNode;
        }
        size++;
    }

    private void linkBefore(Object e, Node succ) {
        Node pred = succ.prev;
        Node newNode = new Node(pred, e, succ);
        succ.prev = newNode;
        if (pred == null) {
            first = newNode;
        } else {
            pred.next = newNode;
        }
        size++;
    }

    private Object unlink(Node x) {
        Object element = x.item;
        Node prev = x.prev;
        Node next = x.next;

        if (prev == null) {
            first = next;
        } else {
            prev.next = next;
            x.prev = null;
        }
        if (next == null) {
            last = prev;
        } else {
            next.prev = prev;
            x.next = null;
        }
        x.item = null;
        size--;
        return element;
    }

    /** Пошук вузла за індексом: прохід із ближчого кінця списку. */
    private Node node(int index) {
        if (index < (size >> 1)) {
            Node x = first;
            for (int i = 0; i < index; i++) x = x.next;
            return x;
        } else {
            Node x = last;
            for (int i = size - 1; i > index; i--) x = x.prev;
            return x;
        }
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    private void checkIndexForAdd(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        int i = 0;
        for (Node x = first; x != null && i < 20; x = x.next, i++) {
            if (i > 0) sb.append(", ");
            sb.append(x.item);
        }
        if (size > 20) sb.append(", ...");
        return sb.append(']').toString();
    }
}

// ======================================================================
// 2) MyLinkedHashSet — множина зі збереженням порядку додавання
// ======================================================================

/**
 * Власна реалізація LinkedHashSet.
 *
 * Хеш-таблиця з ланцюжками (масив кошиків) дає пошук, додавання і видалення
 * в середньому за O(1). Додатково всі елементи зв'язані у двозв'язний список
 * у порядку додавання, тому ітерація йде саме в цьому порядку.
 * Дозволяє один елемент null, як і стандартний LinkedHashSet.
 */
class MyLinkedHashSet<E> implements Iterable<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final float LOAD_FACTOR = 0.75f;

    private static class Entry<E> {
        final E value;
        final int hash;
        Entry<E> nextInBucket; // наступний у тому ж кошику (ланцюжок колізій)
        Entry<E> before;       // попередній у порядку додавання
        Entry<E> after;        // наступний у порядку додавання

        Entry(E value, int hash) {
            this.value = value;
            this.hash = hash;
        }
    }

    private Entry<E>[] table;
    private Entry<E> head; // найстаріший елемент
    private Entry<E> tail; // найновіший елемент
    private int size;

    public MyLinkedHashSet() {
        table = newTable(DEFAULT_CAPACITY);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <E> Entry<E>[] newTable(int capacity) {
        return (Entry<E>[]) new Entry[capacity];
    }

    private static int hash(Object o) {
        if (o == null) return 0;
        int h = o.hashCode();
        return h ^ (h >>> 16); // перемішування старших бітів, як у HashMap
    }

    private int indexFor(int hash, int length) {
        return hash & (length - 1); // довжина таблиці завжди степінь двійки
    }

    private static boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    /** Додає елемент; повертає false, якщо такий уже є. */
    public boolean add(E e) {
        int h = hash(e);
        int idx = indexFor(h, table.length);
        for (Entry<E> x = table[idx]; x != null; x = x.nextInBucket) {
            if (x.hash == h && same(x.value, e)) {
                return false;
            }
        }
        Entry<E> entry = new Entry<>(e, h);
        entry.nextInBucket = table[idx];
        table[idx] = entry;

        // додаємо в кінець списку порядку
        if (tail == null) {
            head = tail = entry;
        } else {
            tail.after = entry;
            entry.before = tail;
            tail = entry;
        }
        size++;
        if (size > table.length * LOAD_FACTOR) {
            resize();
        }
        return true;
    }

    public boolean contains(Object o) {
        int h = hash(o);
        for (Entry<E> x = table[indexFor(h, table.length)]; x != null; x = x.nextInBucket) {
            if (x.hash == h && same(x.value, o)) {
                return true;
            }
        }
        return false;
    }

    /** Видаляє елемент; повертає true, якщо він був у множині. */
    public boolean remove(Object o) {
        int h = hash(o);
        int idx = indexFor(h, table.length);
        Entry<E> prev = null;
        for (Entry<E> x = table[idx]; x != null; prev = x, x = x.nextInBucket) {
            if (x.hash == h && same(x.value, o)) {
                // видаляємо з кошика
                if (prev == null) {
                    table[idx] = x.nextInBucket;
                } else {
                    prev.nextInBucket = x.nextInBucket;
                }
                // видаляємо зі списку порядку
                if (x.before == null) head = x.after; else x.before.after = x.after;
                if (x.after == null) tail = x.before; else x.after.before = x.before;
                size--;
                return true;
            }
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        table = newTable(DEFAULT_CAPACITY);
        head = tail = null;
        size = 0;
    }

    /** Подвоює таблицю і перерозкладає елементи по кошиках. Порядок додавання не змінюється. */
    private void resize() {
        Entry<E>[] newTable = newTable(table.length * 2);
        for (Entry<E> x = head; x != null; x = x.after) {
            int idx = indexFor(x.hash, newTable.length);
            x.nextInBucket = newTable[idx];
            newTable[idx] = x;
        }
        table = newTable;
    }

    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Entry<E> x = head; x != null; x = x.after) {
            result[i++] = x.value;
        }
        return result;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Entry<E> next = head;
            private Entry<E> lastReturned;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
                if (next == null) throw new NoSuchElementException();
                lastReturned = next;
                next = next.after;
                return lastReturned.value;
            }

            @Override
            public void remove() {
                if (lastReturned == null) throw new IllegalStateException();
                MyLinkedHashSet.this.remove(lastReturned.value);
                lastReturned = null;
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        int i = 0;
        for (Entry<E> x = head; x != null && i < 20; x = x.after, i++) {
            if (i > 0) sb.append(", ");
            sb.append(x.value);
        }
        if (size > 20) sb.append(", ...");
        return sb.append(']').toString();
    }
}

// ======================================================================
// 3) MyCache — кеш
// ======================================================================

/**
 * Кеш «ключ — значення».
 *
 * Як і Map:
 *  - значення зберігаються та отримуються за ключем;
 *  - кожному ключу відповідає лише одне значення;
 *  - рівність ключів визначається через equals() і hashCode().
 *
 * На відміну від Map:
 *  - ключі та значення не можуть бути null (NullPointerException);
 *  - записи мають термін дії (expiry): після ttlMillis запис вважається
 *    недійсним і більше не повертається;
 *  - кеш має обмежену місткість (eviction): при переповненні витісняється
 *    запис, який найдовше не використовувався (політика LRU).
 *
 * Будова: власна хеш-таблиця + двозв'язний список порядку використання.
 * На початку списку — найдавніше використаний запис, у кінці — найсвіжіший.
 */
class MyCache<K, V> {

    private static final int DEFAULT_TABLE = 16;

    private static class Entry<K, V> {
        final K key;
        V value;
        final int hash;
        long expiresAt;
        Entry<K, V> nextInBucket;
        Entry<K, V> before;
        Entry<K, V> after;

        Entry(K key, V value, int hash, long expiresAt) {
            this.key = key;
            this.value = value;
            this.hash = hash;
            this.expiresAt = expiresAt;
        }
    }

    private final int maxSize;
    private final long ttlMillis;

    private Entry<K, V>[] table;
    private Entry<K, V> head; // найдавніше використаний (кандидат на витіснення)
    private Entry<K, V> tail; // найсвіжіше використаний
    private int size;

    private int evictions;
    private int expirations;

    /**
     * @param maxSize   максимальна кількість записів
     * @param ttlMillis час життя запису в мілісекундах (0 — без обмеження часу)
     */
    public MyCache(int maxSize, long ttlMillis) {
        if (maxSize <= 0) throw new IllegalArgumentException("maxSize має бути > 0");
        if (ttlMillis < 0) throw new IllegalArgumentException("ttlMillis не може бути від'ємним");
        this.maxSize = maxSize;
        this.ttlMillis = ttlMillis;
        int cap = DEFAULT_TABLE;
        while (cap < maxSize * 4 / 3 + 1) cap <<= 1;
        this.table = newTable(cap);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <K, V> Entry<K, V>[] newTable(int capacity) {
        return (Entry<K, V>[]) new Entry[capacity];
    }

    private static int hash(Object key) {
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int indexFor(int hash) {
        return hash & (table.length - 1);
    }

    private long now() {
        return System.currentTimeMillis();
    }

    private boolean isExpired(Entry<K, V> e) {
        return ttlMillis > 0 && now() >= e.expiresAt;
    }

    private long newExpiry() {
        return ttlMillis > 0 ? now() + ttlMillis : Long.MAX_VALUE;
    }

    /** Додає або замінює значення. Запис стає найсвіжішим, термін дії оновлюється. */
    public void put(K key, V value) {
        if (key == null) throw new NullPointerException("Ключ кешу не може бути null");
        if (value == null) throw new NullPointerException("Значення кешу не може бути null");

        removeExpired();

        Entry<K, V> existing = findEntry(key);
        if (existing != null) {
            existing.value = value;
            existing.expiresAt = newExpiry();
            moveToEnd(existing);
            return;
        }

        if (size >= maxSize) {
            evictions++;
            removeEntry(head); // eviction: витісняємо найдавніше використаний запис
        }

        int h = hash(key);
        int idx = indexFor(h);
        Entry<K, V> e = new Entry<>(key, value, h, newExpiry());
        e.nextInBucket = table[idx];
        table[idx] = e;
        linkLast(e);
        size++;
    }

    /** Повертає значення або null, якщо запису немає чи його термін дії минув. */
    public V get(K key) {
        if (key == null) throw new NullPointerException("Ключ кешу не може бути null");
        Entry<K, V> e = findEntry(key);
        if (e == null) return null;
        if (isExpired(e)) {
            expirations++;
            removeEntry(e);
            return null;
        }
        moveToEnd(e); // запис щойно використали
        return e.value;
    }

    public boolean containsKey(K key) {
        if (key == null) throw new NullPointerException("Ключ кешу не може бути null");
        Entry<K, V> e = findEntry(key);
        if (e == null) return false;
        if (isExpired(e)) {
            expirations++;
            removeEntry(e);
            return false;
        }
        return true;
    }

    /** Видаляє запис; повертає true, якщо він був. */
    public boolean remove(K key) {
        if (key == null) throw new NullPointerException("Ключ кешу не може бути null");
        Entry<K, V> e = findEntry(key);
        if (e == null) return false;
        removeEntry(e);
        return true;
    }

    /** Кількість дійсних записів (прострочені перед підрахунком видаляються). */
    public int size() {
        removeExpired();
        return size;
    }

    public void clear() {
        table = newTable(table.length);
        head = tail = null;
        size = 0;
    }

    public int getEvictionCount() {
        return evictions;
    }

    public int getExpirationCount() {
        return expirations;
    }

    // ---------- внутрішні методи ----------

    private Entry<K, V> findEntry(Object key) {
        int h = hash(key);
        for (Entry<K, V> x = table[indexFor(h)]; x != null; x = x.nextInBucket) {
            if (x.hash == h && key.equals(x.key)) {
                return x;
            }
        }
        return null;
    }

    private void removeExpired() {
        if (ttlMillis == 0) return;
        Entry<K, V> x = head;
        while (x != null) {
            Entry<K, V> next = x.after;
            if (isExpired(x)) {
                expirations++;
                removeEntry(x);
            }
            x = next;
        }
    }

    private void removeEntry(Entry<K, V> e) {
        int idx = indexFor(e.hash);
        Entry<K, V> prev = null;
        for (Entry<K, V> x = table[idx]; x != null; prev = x, x = x.nextInBucket) {
            if (x == e) {
                if (prev == null) table[idx] = x.nextInBucket;
                else prev.nextInBucket = x.nextInBucket;
                break;
            }
        }
        unlink(e);
        size--;
    }

    private void linkLast(Entry<K, V> e) {
        e.after = null;
        e.before = tail;
        if (tail == null) head = e; else tail.after = e;
        tail = e;
    }

    private void unlink(Entry<K, V> e) {
        if (e.before == null) head = e.after; else e.before.after = e.after;
        if (e.after == null) tail = e.before; else e.after.before = e.before;
        e.before = e.after = null;
    }

    private void moveToEnd(Entry<K, V> e) {
        if (e != tail) {
            unlink(e);
            linkLast(e);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        for (Entry<K, V> x = head; x != null; x = x.after) {
            sb.append(x.key).append('=').append(x.value);
            if (x.after != null) sb.append(", ");
        }
        return sb.append('}').toString();
    }
}
