package com.company.view;

import com.company.model.Department;
import com.company.model.Employee;
import com.company.model.Task;

import java.io.PrintStream;
import java.util.List;

/** Представлення: меню і виведення даних з бази у вигляді таблиць. */
public class CompanyView {

    public static final String MENU = "\n===== БАЗА ДАНИХ «КОМПАНІЯ» =====\n"
            + "1. Список усіх співробітників\n"
            + "2. Список усіх завдань\n"
            + "3. Співробітники зазначеного відділу\n"
            + "4. Додати завдання співробітнику\n"
            + "5. Завдання зазначеного співробітника\n"
            + "6. Видалити співробітника\n"
            + "0. Вихід\n"
            + "Ваш вибір: ";
    public static final String WRONG_MENU = "Невідомий пункт меню. Введіть число від 0 до 6.";
    public static final String WRONG_NUMBER = "Потрібне ціле додатне число.";
    public static final String NO_DATA = "(немає даних)";
    public static final String BYE = "З'єднання закрито. Роботу завершено.";

    private final PrintStream out;

    public CompanyView() {
        this(System.out);
    }

    public CompanyView(PrintStream out) {
        this.out = out;
    }

    public void print(String text) {
        out.print(text);
    }

    public void println(String text) {
        out.println(text);
    }

    public void printEmployees(String title, List<Employee> employees) {
        out.println(title);
        if (employees.isEmpty()) {
            out.println(NO_DATA);
            return;
        }
        out.printf("%-4s %-13s %-8s %-20s %s%n", "№", "Прізвище", "Ім'я", "Посада", "Відділ");
        for (Employee e : employees) {
            out.printf("%-4d %-13s %-8s %-20s %s%n", e.id(), e.lastName(), e.firstName(),
                    e.position() == null ? "—" : e.position(), e.departmentName());
        }
    }

    public void printTasks(String title, List<Task> tasks) {
        out.println(title);
        if (tasks.isEmpty()) {
            out.println(NO_DATA);
            return;
        }
        out.printf("%-4s %-40s %s%n", "№", "Опис завдання", "Виконавець");
        for (Task t : tasks) {
            out.printf("%-4d %-40s %s%n", t.id(), t.description(), t.employeeName());
        }
    }

    public void printDepartments(List<Department> departments) {
        out.println("Відділи:");
        for (Department d : departments) {
            out.printf("  %d. %s%s%n", d.id(), d.name(), d.phone() == null ? "" : " (тел. " + d.phone() + ")");
        }
    }
}
