package com.company.reflection;

import java.util.Scanner;

/**
 * Завдання 10.1. Консольний додаток: рядок створюється як літерал і як введений
 * з клавіатури, а потім змінюється через рефлексію.
 *
 * Запуск: java --add-opens java.base/java.lang=ALL-UNNAMED com.company.reflection.ReflectionMain
 */
public class ReflectionMain {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        System.out.println("Java " + System.getProperty("java.version")
                + ", текст рядка зберігається в полі: private final " + StringModifier.describeValueField());

        try {
            // 1. Рядок-літерал, значення для заміни задане програмно
            System.out.println("\n=== 1. Рядок, створений як літерал ===");
            String literal = "Hello, Java!";
            String sameLiteral = "Hello, Java!";   // той самий об'єкт із пулу рядків
            System.out.println("До зміни:    literal = \"" + literal + "\"");
            StringModifier.setValue(literal, "Рядок змінено рефлексією");
            System.out.println("Після зміни: literal = \"" + literal + "\"");
            System.out.println("Інша змінна з тим самим літералом теж змінилася: sameLiteral = \""
                    + sameLiteral + "\" (literal == sameLiteral: " + (literal == sameLiteral) + ")");

            // 2. Рядок, введений з клавіатури; значення для заміни теж з клавіатури
            System.out.println("\n=== 2. Рядок, введений з клавіатури ===");
            String typed = readNonEmpty(scanner, "Введіть рядок: ");
            String replacement = readNonEmpty(scanner, "Введіть нове значення для цього рядка: ");
            System.out.println("До зміни:    typed = \"" + typed + "\", довжина " + typed.length());
            StringModifier.setValue(typed, replacement);
            System.out.println("Після зміни: typed = \"" + typed + "\", довжина " + typed.length());
            System.out.println("Це той самий об'єкт, змінився лише його вміст: identityHashCode = "
                    + System.identityHashCode(typed));
        } catch (IllegalStateException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    private static String readNonEmpty(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Введення завершилося");
            }
            String line = scanner.nextLine();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Рядок не може бути порожнім.");
        }
    }
}
