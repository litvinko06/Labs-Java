
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

// Інтерфейс для відображення фігури
interface Drawable {
    void draw();
}

// Абстрактний базовий клас геометричної фігури
abstract class Shape implements Drawable {
    private final String shapeColor;

    public Shape(String shapeColor) {
        this.shapeColor = shapeColor;
    }

    public String getShapeColor() {
        return shapeColor;
    }

    public abstract double calcArea();

    @Override
    public void draw() {
        System.out.println("Малювання фігури -> " + this);
    }

    @Override
    public String toString() {
        return String.format("Колір: %-10s | Площа: %8.2f",
                shapeColor, calcArea());
    }
}

// Клас Прямокутник
class Rectangle extends Shape {
    private final double width;
    private final double height;

    public Rectangle(String shapeColor, double width, double height) {
        super(shapeColor);
        this.width = width;
        this.height = height;
    }

    @Override
    public double calcArea() {
        return width * height;
    }

    @Override
    public String toString() {
        return String.format("Прямокутник (a=%.1f, b=%.1f) | %s",
                width, height, super.toString());
    }
}

// Клас Трикутник (прямокутний за двома катетами)
class Triangle extends Shape {
    private final double base;
    private final double height;

    public Triangle(String shapeColor, double base, double height) {
        super(shapeColor);
        this.base = base;
        this.height = height;
    }

    @Override
    public double calcArea() {
        return 0.5 * base * height;
    }

    @Override
    public String toString() {
        return String.format("Трикутник (a=%.1f, h=%.1f) | %s",
                base, height, super.toString());
    }
}

// Клас Коло
class Circle extends Shape {
    private final double radius;

    public Circle(String shapeColor, double radius) {
        super(shapeColor);
        this.radius = radius;
    }

    @Override
    public double calcArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public String toString() {
        return String.format("Коло (r=%.1f) | %s",
                radius, super.toString());
    }
}

// Представлення (View)
class ShapeView {

    public void printHeader(String title) {
        System.out.println("\n=== " + title + " ===");
    }

    public void displayShapes(Shape[] shapes) {
        if (shapes == null || shapes.length == 0) {
            System.out.println("Набір даних порожній.");
            return;
        }

        for (int i = 0; i < shapes.length; i++) {
            System.out.printf("%2d. %s%n", i + 1, shapes[i]);
        }
    }

    public void displayTotalArea(double totalArea) {
        System.out.printf("Сумарна площа всіх фігур: %.2f%n",
                totalArea);
    }

    public void displayAreaByType(String typeName, double area) {
        System.out.printf("Сумарна площа фігур виду [%s]: %.2f%n",
                typeName, area);
    }
}

// Контролер (Controller)
class ShapeController {
    private Shape[] shapes;
    private final ShapeView view;

    // Заздалегідь підготовлений набір значень для ініціалізації
    private static final String[] COLORS = {
            "Червоний", "Синій", "Зелений",
            "Жовтий", "Чорний", "Білий"
    };

    private static final double[] DIMENSIONS = {
            2.0, 3.5, 4.0, 5.5, 6.0, 7.5, 8.0, 10.0
    };

    public ShapeController(ShapeView view) {
        this.view = view;
    }

    // Генерація масиву з фігур випадковим чином
    public void generateShapes(int count) {
        shapes = new Shape[count];
        Random random = new Random();

        for (int i = 0; i < count; i++) {
            String color = COLORS[random.nextInt(COLORS.length)];
            double param1 = DIMENSIONS[random.nextInt(DIMENSIONS.length)];
            double param2 = DIMENSIONS[random.nextInt(DIMENSIONS.length)];
            int shapeType = random.nextInt(3);

            switch (shapeType) {
                case 0:
                    shapes[i] = new Rectangle(color, param1, param2);
                    break;
                case 1:
                    shapes[i] = new Triangle(color, param1, param2);
                    break;
                default:
                    shapes[i] = new Circle(color, param1);
                    break;
            }
        }
    }

    // Відображення початкового набору
    public void showAllShapes() {
        view.printHeader("ПОЧАТКОВИЙ НАБІР ФІГУР");
        view.displayShapes(shapes);
    }

    // Обчислення сумарної площі всіх фігур
    public void calculateAndShowTotalArea() {
        double total = 0;

        for (Shape shape : shapes) {
            total += shape.calcArea();
        }

        view.printHeader("ОБЧИСЛЕННЯ ПЛОЩ");
        view.displayTotalArea(total);
    }

    // Обчислення сумарної площі фігур певного виду
    public void calculateAndShowAreaByType(
            Class<? extends Shape> shapeClass,
            String typeDisplayName) {

        double total = 0;

        for (Shape shape : shapes) {
            if (shapeClass.isInstance(shape)) {
                total += shape.calcArea();
            }
        }

        view.displayAreaByType(typeDisplayName, total);
    }

    // Сортування за збільшенням площі з використанням Comparator
    public void sortByAreaAscending() {
        Shape[] sorted = Arrays.copyOf(shapes, shapes.length);

        Arrays.sort(sorted, new Comparator<Shape>() {
            @Override
            public int compare(Shape s1, Shape s2) {
                return Double.compare(s1.calcArea(), s2.calcArea());
            }
        });

        view.printHeader("ВПОРЯДКУВАННЯ ЗА ЗБІЛЬШЕННЯМ ПЛОЩІ");
        view.displayShapes(sorted);
    }

    // Сортування за кольором фігур
    public void sortByColor() {
        Shape[] sorted = Arrays.copyOf(shapes, shapes.length);

        Arrays.sort(sorted, new Comparator<Shape>() {
            @Override
            public int compare(Shape s1, Shape s2) {
                return s1.getShapeColor().compareTo(s2.getShapeColor());
            }
        });

        view.printHeader("ВПОРЯДКУВАННЯ ЗА КОЛЬОРОМ (ЗА АЛФАВІТОМ)");
        view.displayShapes(sorted);
    }

    // Демонстрація методу draw()
    public void demonstrateDraw() {
        view.printHeader("ВИКЛИК МЕТОДУ DRAW() ДЛЯ ПЕРШИХ 3 ФІГУР");

        for (int i = 0; i < Math.min(3, shapes.length); i++) {
            shapes[i].draw();
        }
    }
}

// Головний клас програми
public class ShapesMvcApp {

    public static void main(String[] args) {
        ShapeView view = new ShapeView();
        ShapeController controller = new ShapeController(view);

        // Створюємо набір із 12 фігур
        controller.generateShapes(12);

        // 1. Відображення початкового набору
        controller.showAllShapes();

        // 2. Обчислення сумарної площі всіх фігур та окремих видів
        controller.calculateAndShowTotalArea();
        controller.calculateAndShowAreaByType(
                Rectangle.class, "Прямокутник");
        controller.calculateAndShowAreaByType(
                Triangle.class, "Трикутник");
        controller.calculateAndShowAreaByType(
                Circle.class, "Коло");

        // 3. Впорядкування за збільшенням площі
        controller.sortByAreaAscending();

        // 4. Впорядкування за кольором
        controller.sortByColor();

        // 5. Демонстрація роботи методу draw()
        controller.demonstrateDraw();
    }
}
