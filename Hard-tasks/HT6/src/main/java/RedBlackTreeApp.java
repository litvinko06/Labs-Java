import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Scanner;
import java.util.function.Consumer;


public class RedBlackTreeApp {

    private static final Random RANDOM = new Random();
    private static final Scanner IN = new Scanner(System.in);

    public static void main(String[] args) {
        RedBlackTree tree = new RedBlackTree();

        while (true) {
            printMenu();
            String choice = readLine("Ваш вибір: ");
            if (choice == null) return; // кінець введення
            System.out.println();
            switch (choice.trim()) {
                case "1": fillRandom(tree, false); break;
                case "2": fillRandom(tree, true); break;
                case "3": fillFromKeyboard(tree); break;
                case "4": addOne(tree); break;
                case "5": deleteOne(tree); break;
                case "6": showTraversals(tree); break;
                case "7": showTree(tree); break;
                case "8": findOne(tree); break;
                case "9":
                    tree.clear();
                    System.out.println("Дерево очищено.");
                    break;
                case "0":
                    System.out.println("До побачення!");
                    return;
                default:
                    System.out.println("Невідомий пункт меню.");
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("========= ЧЕРВОНО-ЧОРНЕ ДЕРЕВО =========");
        System.out.println("1 - заповнити випадковими числами (довільний порядок)");
        System.out.println("2 - заповнити випадковими числами (за зростанням)");
        System.out.println("3 - ввести числа з клавіатури");
        System.out.println("4 - додати одне число");
        System.out.println("5 - видалити число");
        System.out.println("6 - обходи дерева");
        System.out.println("7 - відобразити дерево");
        System.out.println("8 - знайти число");
        System.out.println("9 - очистити дерево");
        System.out.println("0 - вихід");
    }

    // ---------------- пункти меню ----------------

    private static void fillRandom(RedBlackTree tree, boolean sorted) {
        Integer count = readInt("Скільки чисел згенерувати (1-100): ", 1, 100);
        if (count == null) return;

        int[] array = new int[count];
        for (int i = 0; i < count; i++) {
            array[i] = RANDOM.nextInt(100); // числа від 0 до 99
        }
        if (sorted) {
            Arrays.sort(array);
        }

        tree.clear();
        System.out.println((sorted ? "Масив, впорядкований за зростанням" : "Масив у довільному порядку")
                + " (порядок додавання):");
        System.out.println(Arrays.toString(array));
        int added = 0;
        for (int value : array) {
            if (tree.insert(value)) added++;
        }
        System.out.println("Додано вузлів: " + added
                + (added < count ? " (дублікати " + (count - added) + " шт. пропущено)" : ""));
        System.out.println();
        showTree(tree);
    }

    private static void fillFromKeyboard(RedBlackTree tree) {
        String line = readLine("Введіть цілі числа через пробіл або кому: ");
        if (line == null) return;
        tree.clear();
        List<Integer> order = new ArrayList<>();
        for (String token : line.split("[\\s,;]+")) {
            if (token.isEmpty()) continue;
            try {
                int value = Integer.parseInt(token);
                if (tree.insert(value)) order.add(value);
                else System.out.println("Число " + value + " вже є в дереві, пропущено.");
            } catch (NumberFormatException e) {
                System.out.println("\"" + token + "\" не є цілим числом, пропущено.");
            }
        }
        System.out.println("Порядок додавання: " + order);
        System.out.println();
        showTree(tree);
    }

    private static void addOne(RedBlackTree tree) {
        Integer value = readInt("Число для додавання: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
        if (value == null) return;
        if (tree.insert(value)) {
            System.out.println("Число " + value + " додано.");
            System.out.println();
            showTree(tree);
        } else {
            System.out.println("Число " + value + " вже є в дереві.");
        }
    }

    private static void deleteOne(RedBlackTree tree) {
        if (tree.isEmpty()) {
            System.out.println("Дерево порожнє.");
            return;
        }
        Integer value = readInt("Число для видалення: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
        if (value == null) return;
        if (tree.delete(value)) {
            System.out.println("Число " + value + " видалено.");
            System.out.println();
            showTree(tree);
        } else {
            System.out.println("Числа " + value + " немає в дереві.");
        }
    }

    private static void findOne(RedBlackTree tree) {
        Integer value = readInt("Число для пошуку: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
        if (value == null) return;
        System.out.println(tree.contains(value)
                ? "Число " + value + " є в дереві."
                : "Числа " + value + " немає в дереві.");
    }

    private static void showTraversals(RedBlackTree tree) {
        if (tree.isEmpty()) {
            System.out.println("Дерево порожнє.");
            return;
        }
        System.out.println("Симетричний обхід (in-order, за зростанням): " + collect(tree::inOrder));
        System.out.println("Прямий обхід (pre-order):                   " + collect(tree::preOrder));
        System.out.println("Зворотний обхід (post-order):               " + collect(tree::postOrder));
        System.out.println("Обхід у ширину (по рівнях):                 " + collect(tree::levelOrder));
    }

    private static void showTree(RedBlackTree tree) {
        System.out.println(tree.draw());
        System.out.println("Вузлів: " + tree.size() + ", висота: " + tree.height()
                + ", чорна висота: " + tree.blackHeight()
                + ", властивості червоно-чорного дерева: "
                + (tree.isValid() ? "виконуються" : "ПОРУШЕНО"));
    }

    private static String collect(Consumer<Consumer<RedBlackTree.Node>> traversal) {
        StringBuilder sb = new StringBuilder();
        traversal.accept(n -> sb.append(n.label()).append(' '));
        return sb.toString().trim();
    }

    // ---------------- введення ----------------

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!IN.hasNextLine()) {
            System.out.println();
            return null;
        }
        return IN.nextLine();
    }

    private static Integer readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            if (line == null) return null;
            try {
                int value = Integer.parseInt(line.trim());
                if (value < min || value > max) {
                    System.out.println("Число має бути від " + min + " до " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Потрібно ввести ціле число.");
            }
        }
    }
}

// ======================================================================
// Червоно-чорне дерево
// ======================================================================

class RedBlackTree {

    static final boolean RED = true;
    static final boolean BLACK = false;

    /** Вузол дерева. */
    static final class Node {
        int key;
        boolean color;
        Node left;
        Node right;
        Node parent;

        Node(int key, boolean color) {
            this.key = key;
            this.color = color;
        }

        /** Підпис вузла: число і колір (R — червоний, B — чорний). */
        String label() {
            return key + (color == RED ? "R" : "B");
        }
    }

    /**
     * Спільний чорний листок NIL (сторожовий вузол). Усі «порожні» посилання
     * вказують на нього, тому не треба перевіряти на null під час балансування.
     */
    private final Node nil;
    private Node root;
    private int size;

    RedBlackTree() {
        nil = new Node(0, BLACK);
        nil.left = nil.right = nil.parent = nil;
        root = nil;
    }

    int size() {
        return size;
    }

    boolean isEmpty() {
        return size == 0;
    }

    void clear() {
        root = nil;
        size = 0;
    }

    boolean contains(int key) {
        return find(key) != nil;
    }

    private Node find(int key) {
        Node x = root;
        while (x != nil && x.key != key) {
            x = key < x.key ? x.left : x.right;
        }
        return x;
    }

    // ---------------- повороти ----------------

    /**
     * Лівий поворот навколо x:
     *       x                y
     *      / \              / \
     *     a   y     =>     x   c
     *        / \          / \
     *       b   c        a   b
     */
    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != nil) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == nil) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    /** Правий поворот навколо x (дзеркальний до лівого). */
    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != nil) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == nil) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    // ---------------- додавання ----------------

    /** Додає ключ. Повертає false, якщо такий ключ уже є (дублікати не зберігаються). */
    boolean insert(int key) {
        Node parent = nil;
        Node x = root;
        while (x != nil) {
            parent = x;
            if (key == x.key) return false;
            x = key < x.key ? x.left : x.right;
        }

        Node z = new Node(key, RED); // новий вузол завжди червоний
        z.left = z.right = nil;
        z.parent = parent;
        if (parent == nil) root = z;
        else if (key < parent.key) parent.left = z;
        else parent.right = z;

        size++;
        insertFixup(z);
        return true;
    }

    /** Відновлення властивостей після додавання. */
    private void insertFixup(Node z) {
        while (z.parent.color == RED) {
            Node grand = z.parent.parent;
            if (z.parent == grand.left) {
                Node uncle = grand.right;
                if (uncle.color == RED) {
                    // випадок 1: дядько червоний — перефарбовуємо і піднімаємося вище
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    grand.color = RED;
                    z = grand;
                } else {
                    if (z == z.parent.right) {
                        // випадок 2: «трикутник» — зводимо до випадку 3
                        z = z.parent;
                        rotateLeft(z);
                    }
                    // випадок 3: «лінія» — поворот діда і перефарбування
                    z.parent.color = BLACK;
                    grand.color = RED;
                    rotateRight(grand);
                }
            } else {
                Node uncle = grand.left;
                if (uncle.color == RED) {
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    grand.color = RED;
                    z = grand;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = BLACK;
                    grand.color = RED;
                    rotateLeft(grand);
                }
            }
        }
        root.color = BLACK; // корінь завжди чорний
    }

    // ---------------- видалення ----------------

    /** Видаляє ключ. Повертає false, якщо ключа немає. */
    boolean delete(int key) {
        Node z = find(key);
        if (z == nil) return false;

        Node y = z;                 // вузол, який фізично зникає з дерева
        boolean yOriginalColor = y.color;
        Node x;                     // вузол, що стає на місце y

        if (z.left == nil) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == nil) {
            x = z.left;
            transplant(z, z.left);
        } else {
            // два нащадки: замінюємо z його наступником (мінімум правого піддерева)
            y = minimum(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }

        size--;
        // якщо зник чорний вузол, на шляху через x бракує одного чорного
        if (yOriginalColor == BLACK) deleteFixup(x);
        nil.parent = nil;
        return true;
    }

    /** Ставить піддерево v на місце піддерева u. */
    private void transplant(Node u, Node v) {
        if (u.parent == nil) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        v.parent = u.parent;
    }

    private Node minimum(Node x) {
        while (x.left != nil) x = x.left;
        return x;
    }

    /** Відновлення властивостей після видалення («подвійний чорний» x). */
    private void deleteFixup(Node x) {
        while (x != root && x.color == BLACK) {
            if (x == x.parent.left) {
                Node w = x.parent.right; // брат
                if (w.color == RED) {
                    // випадок 1: брат червоний — поворот, щоб брат став чорним
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }
                if (w.left.color == BLACK && w.right.color == BLACK) {
                    // випадок 2: обидва нащадки брата чорні — перефарбовуємо брата
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.right.color == BLACK) {
                        // випадок 3: дальній нащадок брата чорний — зводимо до випадку 4
                        w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = x.parent.right;
                    }
                    // випадок 4: дальній нащадок брата червоний — поворот і завершення
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.right.color = BLACK;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {
                Node w = x.parent.left;
                if (w.color == RED) {
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }
                if (w.right.color == BLACK && w.left.color == BLACK) {
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.left.color == BLACK) {
                        w.right.color = BLACK;
                        w.color = RED;
                        rotateLeft(w);
                        w = x.parent.left;
                    }
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.left.color = BLACK;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }
        x.color = BLACK;
    }

    // ---------------- обходи ----------------

    /** Симетричний обхід: ліве піддерево, вузол, праве піддерево (дає ключі за зростанням). */
    void inOrder(Consumer<Node> visit) {
        inOrder(root, visit);
    }

    private void inOrder(Node x, Consumer<Node> visit) {
        if (x == nil) return;
        inOrder(x.left, visit);
        visit.accept(x);
        inOrder(x.right, visit);
    }

    /** Прямий обхід: вузол, ліве, праве. */
    void preOrder(Consumer<Node> visit) {
        preOrder(root, visit);
    }

    private void preOrder(Node x, Consumer<Node> visit) {
        if (x == nil) return;
        visit.accept(x);
        preOrder(x.left, visit);
        preOrder(x.right, visit);
    }

    /** Зворотний обхід: ліве, праве, вузол. */
    void postOrder(Consumer<Node> visit) {
        postOrder(root, visit);
    }

    private void postOrder(Node x, Consumer<Node> visit) {
        if (x == nil) return;
        postOrder(x.left, visit);
        postOrder(x.right, visit);
        visit.accept(x);
    }

    /** Обхід у ширину (по рівнях) за допомогою черги. */
    void levelOrder(Consumer<Node> visit) {
        if (root == nil) return;
        Queue<Node> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Node x = queue.poll();
            visit.accept(x);
            if (x.left != nil) queue.add(x.left);
            if (x.right != nil) queue.add(x.right);
        }
    }

    // ---------------- характеристики та перевірка ----------------

    int height() {
        return height(root);
    }

    private int height(Node x) {
        return x == nil ? 0 : 1 + Math.max(height(x.left), height(x.right));
    }

    /** Кількість чорних вузлів на шляху від кореня до листка (без NIL). */
    int blackHeight() {
        int h = 0;
        for (Node x = root; x != nil; x = x.left) {
            if (x.color == BLACK) h++;
        }
        return h;
    }

    /** Перевіряє всі властивості червоно-чорного дерева. */
    boolean isValid() {
        if (root == nil) return true;
        if (root.color != BLACK) return false;
        return check(root, Long.MIN_VALUE, Long.MAX_VALUE) >= 0;
    }

    /** Повертає чорну висоту піддерева або -1, якщо властивість порушено. */
    private int check(Node x, long min, long max) {
        if (x == nil) return 0;
        if (x.key <= min || x.key >= max) return -1; // порядок дерева пошуку
        if (x.color == RED && (x.left.color == RED || x.right.color == RED)) return -1;
        int l = check(x.left, min, x.key);
        int r = check(x.right, x.key, max);
        if (l < 0 || r < 0 || l != r) return -1;
        return l + (x.color == BLACK ? 1 : 0);
    }

    // ---------------- відображення ----------------

    /**
     * Малює дерево «згори вниз» по рівнях. Кожен вузол має свою колонку
     * (за порядком симетричного обходу), тому підписи не перекриваються.
     * Під вузлами рисками показано, куди йдуть гілки до нащадків.
     */
    String draw() {
        if (root == nil) return "(дерево порожнє)";

        // 1. Позиції вузлів: x — колонка за in-order, з урахуванням ширини підписів
        List<Node> ordered = new ArrayList<>();
        inOrder(ordered::add);
        int[] column = new int[ordered.size()];
        java.util.Map<Node, Integer> center = new java.util.HashMap<>();
        java.util.Map<Node, Integer> depth = new java.util.HashMap<>();
        int pos = 0;
        for (int i = 0; i < ordered.size(); i++) {
            Node n = ordered.get(i);
            column[i] = pos;
            center.put(n, pos + n.label().length() / 2);
            pos += n.label().length() + 1;
        }
        int width = pos;
        computeDepth(root, 0, depth);
        int h = height();

        // 2. Для кожного рівня — рядок з вузлами і рядок з гілками
        StringBuilder out = new StringBuilder();
        for (int level = 0; level < h; level++) {
            char[] nodes = blank(width);
            char[] branches = blank(width);
            boolean anyBranch = false;
            for (int i = 0; i < ordered.size(); i++) {
                Node n = ordered.get(i);
                if (depth.get(n) != level) continue;
                String label = n.label();
                for (int k = 0; k < label.length(); k++) nodes[column[i] + k] = label.charAt(k);

                int c = center.get(n);
                if (n.left != nil) {
                    int lc = center.get(n.left);
                    branches[lc] = '┌';
                    for (int k = lc + 1; k < c; k++) branches[k] = '─';
                    anyBranch = true;
                }
                if (n.right != nil) {
                    int rc = center.get(n.right);
                    for (int k = c + 1; k < rc; k++) branches[k] = '─';
                    branches[rc] = '┐';
                    anyBranch = true;
                }
                if (n.left != nil || n.right != nil) {
                    branches[c] = n.left != nil && n.right != nil ? '┴'
                            : n.left != nil ? '┘' : '└';
                }
            }
            out.append(rtrim(nodes)).append('\n');
            if (anyBranch) out.append(rtrim(branches)).append('\n');
        }
        out.append("(R — червоний вузол, B — чорний вузол)");
        return out.toString();
    }

    private void computeDepth(Node x, int d, java.util.Map<Node, Integer> depth) {
        if (x == nil) return;
        depth.put(x, d);
        computeDepth(x.left, d + 1, depth);
        computeDepth(x.right, d + 1, depth);
    }

    private static char[] blank(int width) {
        char[] row = new char[width];
        Arrays.fill(row, ' ');
        return row;
    }

    private static String rtrim(char[] row) {
        int end = row.length;
        while (end > 0 && row[end - 1] == ' ') end--;
        return new String(row, 0, end);
    }
}
