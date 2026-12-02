import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Predicate;

public class CuratorJournalApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final List<CuratorJournalEntry> journal = new ArrayList<>();

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static void main(String[] args) {

        while (true) {
            System.out.println("\nЖурнал куратора");
            System.out.println("1. Додати новий запис");
            System.out.println("2. Відобразити всі записи (" + journal.size() + ")");
            System.out.println("0. Вихід");
            System.out.print("Оберіть дію: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    CuratorJournalEntry newEntry = createEntryFromInput();
                    journal.add(newEntry);
                    System.out.println("Запис успішно додано до журналу!");
                    break;

                case "2":
                    displayAllEntries();
                    break;

                case "0":
                    System.out.println("Роботу програми завершено.");
                    scanner.close();
                    return;

                default:
                    System.out.println("Помилка: невідома команда. Введіть 1, 2 або 0.");
            }
        }
    }

    // Покрокове зчитування полів із миттєвою валідацією
    private static CuratorJournalEntry createEntryFromInput() {

        System.out.println("\nСтворення нового запису");

        // 1. Прізвище
        String lastName = promptValidString(
                "Введіть прізвище студента: ",
                "Помилка: прізвище має містити лише літери (мінімум 2 символи).",
                s -> s.matches("^[А-Яа-яЇїІіЄєҐґA-Za-z'’-]{2,40}$")
        );

        // 2. Ім'я
        String firstName = promptValidString(
                "Введіть ім'я студента: ",
                "Помилка: ім'я має містити лише літери (мінімум 2 символи).",
                s -> s.matches("^[А-Яа-яЇїІіЄєҐґA-Za-z'’-]{2,40}$")
        );

        // 3. Дата народження
        LocalDate birthDate = promptValidDate(
                "Введіть дату народження (формат ДД.ММ.РРРР, наприклад 15.05.2005): "
        );

        // 4. Телефон
        String phone = promptValidString(
                "Введіть телефон студента (формат +380XXXXXXXXX або 0XXXXXXXXX): ",
                "Помилка: неправильний формат телефону. Приклад: +380991234567 або 0991234567.",
                s -> s.matches("^(\\+380|0)\\d{9}$")
        );

        // 5. Домашня адреса
        System.out.println("Введення домашньої адреси:");

        String street = promptValidString(
                "Вулиця: ",
                "Помилка: назва вулиці не може бути порожньою (мінімум 2 символи).",
                s -> s.matches("^[А-Яа-яЇїІіЄєҐґA-Za-z0-9\\s.'’-]{2,60}$")
        );

        String building = promptValidString(
                "Номер будинку (наприклад, 12 або 12-А): ",
                "Помилка: введіть коректний номер будинку (починається з цифри).",
                s -> s.matches("^\\d+[А-Яа-яЇїІіЄєҐґA-Za-z0-9/-]*$")
        );

        String apartment = promptValidString(
                "Номер квартири (тільки цифри): ",
                "Помилка: номер квартири має складатися з цифр (від 1 до 9999).",
                s -> s.matches("^[1-9]\\d{0,3}$")
        );

        CuratorJournalEntry.Address address =
                new CuratorJournalEntry.Address(street, building, apartment);

        return new CuratorJournalEntry(
                lastName, firstName, birthDate, phone, address
        );
    }

    // Універсальний метод для перевірки рядкових полів у циклі
    private static String promptValidString(
            String prompt,
            String errorMessage,
            Predicate<String> validator) {

        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            if (validator.test(input)) {
                return input;
            }

            System.out.println(errorMessage);
        }
    }

    // Спеціалізований метод для перевірки дати народження
    private static LocalDate promptValidDate(String prompt) {

        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                LocalDate date = LocalDate.parse(input, DATE_FORMATTER);
                LocalDate now = LocalDate.now();

                if (date.isAfter(now.minusYears(14))
                        || date.isBefore(now.minusYears(100))) {
                    System.out.println(
                            "Помилка: вік студента має бути від 14 до 100 років."
                    );
                    continue;
                }

                return date;

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Помилка: неправильна дата або формат. "
                                + "Використовуйте ДД.ММ.РРРР (наприклад, 24.08.2004)."
                );
            }
        }
    }

    // Виведення всіх записів
    private static void displayAllEntries() {

        System.out.println("\nУсі записи в журналі куратора");

        if (journal.isEmpty()) {
            System.out.println("Журнал наразі порожній.");
            return;
        }

        for (int i = 0; i < journal.size(); i++) {
            System.out.println((i + 1) + ". " + journal.get(i));
        }
    }
}