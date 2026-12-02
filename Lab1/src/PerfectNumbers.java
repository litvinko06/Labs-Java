import java.util.Scanner;

public class PerfectNumbers {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Введіть верхню межу діапазону (позитивне ціле число): ");

        // Перевірка, чи введено коректне ціле число
        if (!scanner.hasNextLong()) {
            System.out.println("Помилка: потрібно ввести ціле число.");
            return;
        }

        long limit = scanner.nextLong();

        if (limit < 1) {
            System.out.println("Помилка: число має бути більшим за 0.");
            return;
        }

        System.out.println("Досконалі числа в діапазоні від 1 до " + limit + ":");
        boolean found = false;

        for (long i = 2; i <= limit; i++) {
            if (isPerfect(i)) {
                System.out.println(i);
                found = true;
            }
        }

        if (!found) {
            System.out.println("У вказаному діапазоні досконалих чисел не знайдено.");
        }

        scanner.close();
    }

    // Оптимізований метод перевірки числа на досконалість
    public static boolean isPerfect(long number) {
        if (number <= 1) {
            return false;
        }

        long sum = 1; // 1 завжди є дільником для будь-якого числа > 1

        // Шукаємо дільники лише до квадратного кореня з числа
        for (long d = 2; d * d <= number; d++) {
            if (number % d == 0) {
                sum += d;

                // Додаємо парний дільник, якщо він не збігається з поточним
                if (d * d != number) {
                    sum += number / d;
                }
            }
        }

        return sum == number;
    }
}