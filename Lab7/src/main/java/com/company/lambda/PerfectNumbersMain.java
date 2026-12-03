package com.company.lambda;

import java.util.Arrays;
import java.util.Scanner;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class PerfectNumbersMain {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        Consumer<String> print = System.out::println;   // посилання на метод — теж лямбда

        Supplier<Long> readLimit = () -> {
            while (true) {
                System.out.print("Введіть верхню межу діапазону (1 – " + PerfectNumbers.MAX_LIMIT + "): ");
                if (!scanner.hasNextLine()) {
                    return null;
                }
                String line = scanner.nextLine();
                if (PerfectNumbers.IS_VALID_LIMIT.test(line)) {
                    return Long.parseLong(line.trim());
                }
                print.accept("Помилка: потрібне ціле число від 1 до " + PerfectNumbers.MAX_LIMIT + ".");
            }
        };

        Long limit = args.length > 0 && PerfectNumbers.IS_VALID_LIMIT.test(args[0])
                ? Long.parseLong(args[0].trim())
                : readLimit.get();
        if (limit == null) {
            return;
        }

        long[] perfect = PerfectNumbers.findPerfectNumbers(limit);
        if (perfect.length == 0) {
            print.accept("У діапазоні від 1 до " + limit + " досконалих чисел немає.");
            return;
        }
        print.accept("Досконалі числа в діапазоні від 1 до " + limit + ": " + Arrays.toString(perfect));
        Arrays.stream(perfect)
                .mapToObj(PerfectNumbers.DECOMPOSITION)
                .forEach(line -> print.accept("  " + line));
        print.accept("Усього знайдено: " + perfect.length);
    }
}
