package com.company.controller;

import com.company.dao.DepartmentDao;
import com.company.dao.EmployeeDao;
import com.company.dao.TaskDao;
import com.company.model.Department;
import com.company.model.Employee;
import com.company.view.CompanyView;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Scanner;

/** Контролер: обробляє меню, звертається до DAO і передає результати представленню. */
public class CompanyController {

    private final DepartmentDao departments;
    private final EmployeeDao employees;
    private final TaskDao tasks;
    private final CompanyView view;
    private final Scanner scanner;

    public CompanyController(DepartmentDao departments, EmployeeDao employees, TaskDao tasks,
                             CompanyView view, Scanner scanner) {
        this.departments = departments;
        this.employees = employees;
        this.tasks = tasks;
        this.view = view;
        this.scanner = scanner;
    }

    public void run() {
        while (true) {
            view.print(CompanyView.MENU);
            String choice = readLine();
            if (choice == null || choice.equals("0")) {
                view.println(CompanyView.BYE);
                return;
            }
            try {
                handle(choice);
            } catch (SQLException e) {
                // помилка бази не завершує програму: повідомляємо і показуємо меню знову
                view.println("Помилка бази даних: " + e.getMessage());
            }
        }
    }

    private void handle(String choice) throws SQLException {
        switch (choice) {
            case "1" -> view.printEmployees("Усі співробітники:", employees.findAll());
            case "2" -> view.printTasks("Усі завдання:", tasks.findAll());
            case "3" -> showDepartment();
            case "4" -> addTask();
            case "5" -> showEmployeeTasks();
            case "6" -> deleteEmployee();
            default -> view.println(CompanyView.WRONG_MENU);
        }
    }

    private void showDepartment() throws SQLException {
        view.printDepartments(departments.findAll());
        Integer id = readId("Номер відділу: ");
        if (id == null) {
            return;
        }
        Optional<Department> department = departments.findById(id);
        if (department.isEmpty()) {
            view.println("Відділу з номером " + id + " немає.");
            return;
        }
        view.printEmployees("Співробітники відділу «" + department.get().name() + "»:",
                employees.findByDepartment(id));
    }

    private void addTask() throws SQLException {
        Optional<Employee> employee = askEmployee();
        if (employee.isEmpty()) {
            return;
        }
        while (true) {
            view.print("Опис завдання (до " + TaskDao.MAX_DESCRIPTION + " символів): ");
            String description = readLine();
            if (description == null) {
                return;
            }
            try {
                int id = tasks.add(employee.get().id(), description);
                view.println("Завдання №" + id + " додано співробітнику " + employee.get().fullName() + ".");
                return;
            } catch (IllegalArgumentException e) {
                view.println(e.getMessage() + ". Повторіть введення.");
            }
        }
    }

    private void showEmployeeTasks() throws SQLException {
        Optional<Employee> employee = askEmployee();
        if (employee.isPresent()) {
            view.printTasks("Завдання співробітника " + employee.get().fullName() + ":",
                    tasks.findByEmployee(employee.get().id()));
        }
    }

    private void deleteEmployee() throws SQLException {
        Optional<Employee> employee = askEmployee();
        if (employee.isEmpty()) {
            return;
        }
        view.print("Видалити " + employee.get().fullName() + " разом з його завданнями? (так/ні): ");
        String answer = readLine();
        if (answer == null || !answer.equalsIgnoreCase("так")) {
            view.println("Видалення скасовано.");
            return;
        }
        int deletedTasks = employees.delete(employee.get().id());
        if (deletedTasks < 0) {
            view.println("Співробітника вже немає в базі.");
        } else {
            view.println("Співробітника " + employee.get().fullName() + " видалено, видалено завдань: " + deletedTasks + ".");
        }
    }

    /** Запитує номер співробітника і перевіряє, що він є в базі. */
    private Optional<Employee> askEmployee() throws SQLException {
        Integer id = readId("Номер співробітника: ");
        if (id == null) {
            return Optional.empty();
        }
        Optional<Employee> employee = employees.findById(id);
        if (employee.isEmpty()) {
            view.println("Співробітника з номером " + id + " немає.");
        }
        return employee;
    }

    /** Читає додатне ціле число, повторюючи запит після помилки; null — кінець введення. */
    private Integer readId(String prompt) {
        while (true) {
            view.print(prompt);
            String line = readLine();
            if (line == null) {
                return null;
            }
            if (line.matches("\\d{1,9}") && Integer.parseInt(line) > 0) {
                return Integer.parseInt(line);
            }
            view.println(CompanyView.WRONG_NUMBER);
        }
    }

    private String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }
}
