import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.RandomAccess;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class CustomCollections2 {

    public static void main(String[] args) {
        System.out.println("===== MyArrayList<String> =====");
        testList(new MyArrayList<>());
        System.out.println("MyArrayList instanceof RandomAccess: "
                + (new MyArrayList<String>() instanceof RandomAccess));

        System.out.println();
        System.out.println("===== MyLinkedList<String> =====");
        testList(new MyLinkedList<>());

        System.out.println();
        System.out.println("===== Wildcards у списках =====");
        testWildcards();

        System.out.println();
        System.out.println("===== MyLinkedHashSet<E> =====");
        testSet();

        System.out.println();
        System.out.println("===== MyCache<K, V> =====");
        testCache();
    }

    private static void testList(MyList<String> list) {
        list.add("A");
        list.add("B");
        list.add("D");
        list.add(2, "C");
        System.out.println("add + add(2, C):            " + list);

        list.addAll(new String[]{"E", "F"});
        System.out.println("addAll(String[]):           " + list);

        list.addAll(0, new String[]{"X", "Y"});
        System.out.println("addAll(0, String[]):        " + list);

        // get повертає String без приведення типу — у цьому і користь generics
        String third = list.get(3);
        System.out.println("get(3) -> String:           " + third);

        String removed = list.remove(0);
        System.out.println("remove(0) -> " + removed + ":            " + list);

        list.set(0, "Z");
        System.out.println("set(0, Z):                  " + list);
        System.out.println("indexOf(D) = " + list.indexOf("D") + ", indexOf(Q) = " + list.indexOf("Q")
                + ", size() = " + list.size());

        // list.add(42);  // помилка компіляції: у MyList<String> не можна додати Integer

        StringBuilder sb = new StringBuilder();
        for (String s : list) sb.append(s.toLowerCase()); // for-each з типом String
        System.out.println("for-each (toLowerCase):     " + sb);
    }

    private static void testWildcards() {
        // ---- ? extends E: у список Number можна додати список Integer ----
        MyList<Number> numbers = new MyArrayList<>();
        MyList<Integer> ints = new MyLinkedList<>();
        ints.addAll(new Integer[]{1, 2, 3});
        MyList<Double> doubles = new MyArrayList<>();
        doubles.addAll(new Double[]{0.5, 1.5});

        numbers.addAll(ints);     // addAll(Iterable<? extends Number>) приймає MyList<Integer>
        numbers.addAll(doubles);  // і MyList<Double>
        System.out.println("numbers.addAll(ints), addAll(doubles): " + numbers);

        System.out.println("sum(MyList<Integer>) = " + MyCollections.sum(ints));
        System.out.println("sum(MyList<Double>)  = " + MyCollections.sum(doubles));
        System.out.println("sum(MyList<Number>)  = " + MyCollections.sum(numbers));

        // ---- ? super T: копіюємо Integer у список Number / Object ----
        MyList<Object> objects = new MyLinkedList<>();
        objects.add("рядок");
        MyCollections.copy(objects, ints);   // dest: MyList<? super Integer>, src: MyList<? extends Integer>
        System.out.println("copy(MyList<Object>, MyList<Integer>): " + objects);

        MyList<Number> filled = new MyArrayList<>();
        filled.addAll(new Number[]{0, 0, 0});
        MyCollections.fill(filled, 7);       // fill(MyList<? super Integer>, Integer)
        System.out.println("fill(MyList<Number>, 7): " + filled);

        // ---- Consumer / Predicate / Comparator з ? super E ----
        Consumer<Object> printer = o -> System.out.print("<" + o + "> ");
        System.out.print("ints.forEach(Consumer<Object>): ");
        ints.forEach(printer);               // Consumer<? super Integer> приймає Consumer<Object>
        System.out.println();

        Predicate<Number> isBig = n -> n.doubleValue() > 1;
        numbers.removeIf(isBig);             // Predicate<? super Number>
        System.out.println("numbers.removeIf(n > 1): " + numbers);

        MyList<Integer> toSort = new MyLinkedList<>();
        toSort.addAll(new Integer[]{5, 3, 9, 1, 7});
        Comparator<Number> byValueDesc = (a, b) -> Double.compare(b.doubleValue(), a.doubleValue());
        toSort.sort(byValueDesc);            // Comparator<? super Integer> приймає Comparator<Number>
        System.out.println("sort(Comparator<Number>, спадання): " + toSort);

        Integer max = MyCollections.max(toSort, Comparator.<Integer>naturalOrder());
        System.out.println("max(MyList<Integer>) = " + max);

        // ---- ? : друк списку будь-якого типу ----
        System.out.print("print(MyList<?>) для ints:    ");
        MyCollections.print(ints);
        System.out.print("print(MyList<?>) для objects: ");
        MyCollections.print(objects);
    }

    private static void testSet() {
        MyLinkedHashSet<String> set = new MyLinkedHashSet<>();
        set.add("banana");
        set.add("apple");
        set.add("cherry");
        System.out.println("add(apple) ще раз: " + set.add("apple") + " (дублікат не додається)");
        System.out.println("Множина (порядок додавання): " + set);

        MyList<String> more = new MyArrayList<>();
        more.addAll(new String[]{"kiwi", "apple", "mango"});
        set.addAll(more);                    // addAll(Iterable<? extends String>)
        System.out.println("addAll(MyList<String>): " + set);

        MyList<Object> probe = new MyLinkedList<>();
        probe.addAll(new Object[]{"kiwi", "banana"});
        System.out.println("containsAll(MyList<Object> [kiwi, banana]) = " + set.containsAll(probe));

        // множина CharSequence приймає елементи з множини String
        MyLinkedHashSet<CharSequence> chars = new MyLinkedHashSet<>();
        chars.add(new StringBuilder("sb"));
        chars.addAll(set);                   // Iterable<? extends CharSequence>
        System.out.println("MyLinkedHashSet<CharSequence>.addAll(set<String>): " + chars);

        set.remove("apple");
        System.out.println("remove(apple): " + set);
        String first = set.iterator().next(); // ітератор типізований
        System.out.println("перший елемент: " + first);
    }

    private static void testCache() {
        MyCache<String, Integer> cache = new MyCache<>(3, 0);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        cache.get("one");
        cache.put("four", 4); // eviction: витісняється two
        System.out.println("після переповнення (LRU): " + cache);

        // computeIfAbsent(K, Function<? super K, ? extends V>)
        Function<Object, Integer> hashLen = o -> o.toString().length();
        Integer v = cache.computeIfAbsent("seven", hashLen); // Function<Object, Integer> підходить
        System.out.println("computeIfAbsent(seven, Function<Object,Integer>) = " + v + " -> " + cache);

        // putAll(MyCache<? extends K, ? extends V>)
        MyCache<CharSequence, Number> general = new MyCache<>(10, 0);
        general.put(new StringBuilder("sb"), 3.14);
        general.putAll(cache);               // MyCache<String, Integer> -> MyCache<CharSequence, Number>
        System.out.println("MyCache<CharSequence, Number>.putAll(MyCache<String, Integer>): " + general);

        try {
            cache.put(null, 1);
        } catch (NullPointerException e) {
            System.out.println("put(null, 1) -> NullPointerException: " + e.getMessage());
        }
    }
}

// ======================================================================
// MyList<E>
// ======================================================================

interface MyList<E> extends Iterable<E> {

    void add(E e);

    void add(int index, E element);

    /** Додає масив елементів у кінець (E[] приймає і масив підтипу, масиви коваріантні). */
    void addAll(E[] c);

    void addAll(int index, E[] c);

    /** Wildcard: додає елементи будь-якої колекції, тип елементів якої — E або його підтип. */
    void addAll(Iterable<? extends E> c);

    void addAll(int index, Iterable<? extends E> c);

    E get(int index);

    E remove(int index);

    void set(int index, E element);

    int indexOf(Object o);

    int size();

    Object[] toArray();

    default boolean isEmpty() {
        return size() == 0;
    }

    /** Wildcard: дія може приймати E або будь-який його надтип. */
    @Override
    default void forEach(Consumer<? super E> action) {
        if (action == null) throw new NullPointerException();
        for (E e : this) action.accept(e);
    }

    /** Wildcard: умова може бути для E або його надтипу. Повертає true, якщо щось видалено. */
    default boolean removeIf(Predicate<? super E> filter) {
        if (filter == null) throw new NullPointerException();
        boolean removed = false;
        for (int i = size() - 1; i >= 0; i--) {
            if (filter.test(get(i))) {
                remove(i);
                removed = true;
            }
        }
        return removed;
    }

    /** Wildcard: компаратор для E або його надтипу. Сортування вставками (стабільне). */
    @SuppressWarnings("unchecked")
    default void sort(Comparator<? super E> c) {
        if (c == null) throw new NullPointerException();
        Object[] a = toArray();
        for (int i = 1; i < a.length; i++) {
            E key = (E) a[i];
            int j = i - 1;
            while (j >= 0 && c.compare((E) a[j], key) > 0) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
        for (int i = 0; i < a.length; i++) set(i, (E) a[i]);
    }
}

// ======================================================================
// MyArrayList<E>
// ======================================================================

class MyArrayList<E> implements MyList<E>, RandomAccess {

    private static final int DEFAULT_CAPACITY = 10;

    // масив Object[], бо створити new E[] у Java неможливо (стирання типів)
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

    /** Конструктор копіювання з wildcard. */
    public MyArrayList(Iterable<? extends E> source) {
        this();
        addAll(source);
    }

    @Override
    public void add(E e) {
        ensureCapacity(size + 1);
        data[size++] = e;
    }

    @Override
    public void add(int index, E element) {
        checkIndexForAdd(index);
        ensureCapacity(size + 1);
        System.arraycopy(data, index, data, index + 1, size - index);
        data[index] = element;
        size++;
    }

    @Override
    public void addAll(E[] c) {
        addAll(size, c);
    }

    @Override
    public void addAll(int index, E[] c) {
        checkIndexForAdd(index);
        if (c == null) throw new NullPointerException("Масив не може бути null");
        int n = c.length;
        if (n == 0) return;
        ensureCapacity(size + n);
        System.arraycopy(data, index, data, index + n, size - index);
        System.arraycopy(c, 0, data, index, n);
        size += n;
    }

    @Override
    public void addAll(Iterable<? extends E> c) {
        addAll(size, c);
    }

    @Override
    public void addAll(int index, Iterable<? extends E> c) {
        checkIndexForAdd(index);
        if (c == null) throw new NullPointerException("Колекція не може бути null");
        // спершу копіюємо у тимчасовий масив: так безпечно навіть для list.addAll(list)
        Object[] tmp = new Object[8];
        int n = 0;
        for (E e : c) {
            if (n == tmp.length) {
                Object[] bigger = new Object[n * 2];
                System.arraycopy(tmp, 0, bigger, 0, n);
                tmp = bigger;
            }
            tmp[n++] = e;
        }
        if (n == 0) return;
        ensureCapacity(size + n);
        System.arraycopy(data, index, data, index + n, size - index);
        System.arraycopy(tmp, 0, data, index, n);
        size += n;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        checkIndex(index);
        return (E) data[index];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        checkIndex(index);
        E old = (E) data[index];
        int moved = size - index - 1;
        if (moved > 0) System.arraycopy(data, index + 1, data, index, moved);
        data[--size] = null;
        return old;
    }

    @Override
    public void set(int index, E element) {
        checkIndex(index);
        data[index] = element;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if (o == null ? data[i] == null : o.equals(data[i])) return i;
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

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int cursor;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                if (cursor >= size) throw new NoSuchElementException();
                return (E) data[cursor++];
            }
        };
    }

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
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(data[i]);
        }
        return sb.append(']').toString();
    }
}

// ======================================================================
// MyLinkedList<E>
// ======================================================================

class MyLinkedList<E> implements MyList<E> {

    private static class Node<E> {
        E item;
        Node<E> prev;
        Node<E> next;

        Node(Node<E> prev, E item, Node<E> next) {
            this.prev = prev;
            this.item = item;
            this.next = next;
        }
    }

    private Node<E> first;
    private Node<E> last;
    private int size;

    public MyLinkedList() {
    }

    /** Конструктор копіювання з wildcard. */
    public MyLinkedList(Iterable<? extends E> source) {
        addAll(source);
    }

    @Override
    public void add(E e) {
        linkLast(e);
    }

    @Override
    public void add(int index, E element) {
        checkIndexForAdd(index);
        if (index == size) linkLast(element);
        else linkBefore(element, node(index));
    }

    @Override
    public void addAll(E[] c) {
        addAll(size, c);
    }

    @Override
    public void addAll(int index, E[] c) {
        if (c == null) throw new NullPointerException("Масив не може бути null");
        insertAll(index, c);
    }

    @Override
    public void addAll(Iterable<? extends E> c) {
        addAll(size, c);
    }

    @Override
    public void addAll(int index, Iterable<? extends E> c) {
        if (c == null) throw new NullPointerException("Колекція не може бути null");
        // спершу у тимчасовий масив: безпечно для list.addAll(list)
        MyArrayList<E> tmp = new MyArrayList<>();
        for (E e : c) tmp.add(e);
        insertAll(index, tmp.toArray());
    }

    @SuppressWarnings("unchecked")
    private void insertAll(int index, Object[] c) {
        checkIndexForAdd(index);
        if (c.length == 0) return;
        Node<E> succ = (index == size) ? null : node(index);
        Node<E> pred = (succ == null) ? last : succ.prev;
        for (Object o : c) {
            Node<E> newNode = new Node<>(pred, (E) o, null);
            if (pred == null) first = newNode;
            else pred.next = newNode;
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
    public E get(int index) {
        checkIndex(index);
        return node(index).item;
    }

    @Override
    public E remove(int index) {
        checkIndex(index);
        return unlink(node(index));
    }

    @Override
    public void set(int index, E element) {
        checkIndex(index);
        node(index).item = element;
    }

    @Override
    public int indexOf(Object o) {
        int i = 0;
        for (Node<E> x = first; x != null; x = x.next, i++) {
            if (o == null ? x.item == null : o.equals(x.item)) return i;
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
        for (Node<E> x = first; x != null; x = x.next) result[i++] = x.item;
        return result;
    }

    /** Для зв'язного списку removeIf ітератором ефективніший, ніж за індексами. */
    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        if (filter == null) throw new NullPointerException();
        boolean removed = false;
        Node<E> x = first;
        while (x != null) {
            Node<E> next = x.next;
            if (filter.test(x.item)) {
                unlink(x);
                removed = true;
            }
            x = next;
        }
        return removed;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> next = first;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
                if (next == null) throw new NoSuchElementException();
                E item = next.item;
                next = next.next;
                return item;
            }
        };
    }

    private void linkLast(E e) {
        Node<E> l = last;
        Node<E> newNode = new Node<>(l, e, null);
        last = newNode;
        if (l == null) first = newNode;
        else l.next = newNode;
        size++;
    }

    private void linkBefore(E e, Node<E> succ) {
        Node<E> pred = succ.prev;
        Node<E> newNode = new Node<>(pred, e, succ);
        succ.prev = newNode;
        if (pred == null) first = newNode;
        else pred.next = newNode;
        size++;
    }

    private E unlink(Node<E> x) {
        E element = x.item;
        Node<E> prev = x.prev;
        Node<E> next = x.next;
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

    private Node<E> node(int index) {
        if (index < (size >> 1)) {
            Node<E> x = first;
            for (int i = 0; i < index; i++) x = x.next;
            return x;
        } else {
            Node<E> x = last;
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
        for (Node<E> x = first; x != null; x = x.next) {
            sb.append(x.item);
            if (x.next != null) sb.append(", ");
        }
        return sb.append(']').toString();
    }
}

// ======================================================================
// MyCollections — статичні узагальнені методи з wildcards
// ======================================================================

final class MyCollections {

    private MyCollections() {
    }

    /** ? extends Number: читаємо елементи як Number, тип списку може бути Integer, Double тощо. */
    static double sum(MyList<? extends Number> list) {
        double s = 0;
        for (Number n : list) s += n.doubleValue();
        return s;
    }

    /**
     * PECS: src — виробник (? extends T), dest — споживач (? super T).
     * Додає всі елементи src у кінець dest.
     */
    static <T> void copy(MyList<? super T> dest, MyList<? extends T> src) {
        for (T t : src) dest.add(t);
    }

    /** ? super T: у список можна записати T, якщо він зберігає T або надтип. */
    static <T> void fill(MyList<? super T> list, T value) {
        for (int i = 0; i < list.size(); i++) list.set(i, value);
    }

    /** Найбільший елемент: список — виробник T, компаратор — споживач T. */
    static <T> T max(MyList<? extends T> list, Comparator<? super T> cmp) {
        if (list.isEmpty()) throw new NoSuchElementException("Список порожній");
        Iterator<? extends T> it = list.iterator();
        T best = it.next();
        while (it.hasNext()) {
            T cur = it.next();
            if (cmp.compare(cur, best) > 0) best = cur;
        }
        return best;
    }

    /** ? — список будь-якого типу; елементи читаються як Object, додавати не можна. */
    static void print(MyList<?> list) {
        StringBuilder sb = new StringBuilder();
        for (Object o : list) sb.append(o).append(" | ");
        System.out.println(sb.length() == 0 ? "(порожньо)" : sb.substring(0, sb.length() - 3));
    }
}

// ======================================================================
// MyLinkedHashSet<E>
// ======================================================================

class MyLinkedHashSet<E> implements Iterable<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final float LOAD_FACTOR = 0.75f;

    private static class Entry<E> {
        final E value;
        final int hash;
        Entry<E> nextInBucket;
        Entry<E> before;
        Entry<E> after;

        Entry(E value, int hash) {
            this.value = value;
            this.hash = hash;
        }
    }

    private Entry<E>[] table;
    private Entry<E> head;
    private Entry<E> tail;
    private int size;

    public MyLinkedHashSet() {
        table = newTable(DEFAULT_CAPACITY);
    }

    /** Конструктор копіювання з wildcard. */
    public MyLinkedHashSet(Iterable<? extends E> source) {
        this();
        addAll(source);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <E> Entry<E>[] newTable(int capacity) {
        return (Entry<E>[]) new Entry[capacity];
    }

    private static int hash(Object o) {
        if (o == null) return 0;
        int h = o.hashCode();
        return h ^ (h >>> 16);
    }

    private static int indexFor(int hash, int length) {
        return hash & (length - 1);
    }

    private static boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    public boolean add(E e) {
        int h = hash(e);
        int idx = indexFor(h, table.length);
        for (Entry<E> x = table[idx]; x != null; x = x.nextInBucket) {
            if (x.hash == h && same(x.value, e)) return false;
        }
        Entry<E> entry = new Entry<>(e, h);
        entry.nextInBucket = table[idx];
        table[idx] = entry;
        if (tail == null) {
            head = tail = entry;
        } else {
            tail.after = entry;
            entry.before = tail;
            tail = entry;
        }
        size++;
        if (size > table.length * LOAD_FACTOR) resize();
        return true;
    }

    /** Wildcard: додає елементи типу E або його підтипів. Повертає true, якщо множина змінилася. */
    public boolean addAll(Iterable<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) changed = true;
        }
        return changed;
    }

    public boolean contains(Object o) {
        int h = hash(o);
        for (Entry<E> x = table[indexFor(h, table.length)]; x != null; x = x.nextInBucket) {
            if (x.hash == h && same(x.value, o)) return true;
        }
        return false;
    }

    /** Wildcard ?: перевіряти можна колекцію будь-якого типу, бо елементи лише порівнюються. */
    public boolean containsAll(Iterable<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    public boolean remove(Object o) {
        int h = hash(o);
        int idx = indexFor(h, table.length);
        Entry<E> prev = null;
        for (Entry<E> x = table[idx]; x != null; prev = x, x = x.nextInBucket) {
            if (x.hash == h && same(x.value, o)) {
                if (prev == null) table[idx] = x.nextInBucket;
                else prev.nextInBucket = x.nextInBucket;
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
        for (Entry<E> x = head; x != null; x = x.after) result[i++] = x.value;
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
        for (Entry<E> x = head; x != null; x = x.after) {
            sb.append(x.value);
            if (x.after != null) sb.append(", ");
        }
        return sb.append(']').toString();
    }
}

// ======================================================================
// MyCache<K, V>
// ======================================================================

/**
 * Кеш: на відміну від Map не допускає null, має термін дії записів (expiry)
 * і обмежену місткість з витісненням найдавніше використаних записів (eviction, LRU).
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
    private Entry<K, V> head; // найдавніше використаний
    private Entry<K, V> tail; // найсвіжіше використаний
    private int size;

    /**
     * @param maxSize   максимальна кількість записів
     * @param ttlMillis час життя запису в мілісекундах (0 — без обмеження)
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

    private boolean isExpired(Entry<K, V> e) {
        return ttlMillis > 0 && System.currentTimeMillis() >= e.expiresAt;
    }

    private long newExpiry() {
        return ttlMillis > 0 ? System.currentTimeMillis() + ttlMillis : Long.MAX_VALUE;
    }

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
        if (size >= maxSize) removeEntry(head); // eviction
        int h = hash(key);
        int idx = indexFor(h);
        Entry<K, V> e = new Entry<>(key, value, h, newExpiry());
        e.nextInBucket = table[idx];
        table[idx] = e;
        linkLast(e);
        size++;
    }

    /** Wildcards: копіює записи з кешу, де ключі й значення — підтипи K і V. */
    public void putAll(MyCache<? extends K, ? extends V> other) {
        if (other == null) throw new NullPointerException("Кеш не може бути null");
        other.copyTo(this);
    }

    /** Допоміжний метод для putAll: тут типи відомі точно (K, V), тому запис безпечний. */
    private void copyTo(MyCache<? super K, ? super V> target) {
        for (Entry<K, V> x = head; x != null; x = x.after) {
            if (!isExpired(x)) target.put(x.key, x.value);
        }
    }

    public V get(K key) {
        if (key == null) throw new NullPointerException("Ключ кешу не може бути null");
        Entry<K, V> e = findEntry(key);
        if (e == null) return null;
        if (isExpired(e)) {
            removeEntry(e);
            return null;
        }
        moveToEnd(e);
        return e.value;
    }

    /**
     * Wildcards: функція може приймати K або його надтип (? super K)
     * і повертати V або його підтип (? extends V).
     */
    public V computeIfAbsent(K key, Function<? super K, ? extends V> loader) {
        if (loader == null) throw new NullPointerException("Функція не може бути null");
        V value = get(key);
        if (value == null) {
            value = loader.apply(key);
            if (value == null) throw new NullPointerException("Функція повернула null");
            put(key, value);
        }
        return value;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public boolean remove(K key) {
        if (key == null) throw new NullPointerException("Ключ кешу не може бути null");
        Entry<K, V> e = findEntry(key);
        if (e == null) return false;
        removeEntry(e);
        return true;
    }

    public int size() {
        removeExpired();
        return size;
    }

    public void clear() {
        table = newTable(table.length);
        head = tail = null;
        size = 0;
    }

    private Entry<K, V> findEntry(Object key) {
        int h = hash(key);
        for (Entry<K, V> x = table[indexFor(h)]; x != null; x = x.nextInBucket) {
            if (x.hash == h && key.equals(x.key)) return x;
        }
        return null;
    }

    private void removeExpired() {
        if (ttlMillis == 0) return;
        Entry<K, V> x = head;
        while (x != null) {
            Entry<K, V> next = x.after;
            if (isExpired(x)) removeEntry(x);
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
