package com.company;

import com.company.controller.CompanyController;
import com.company.dao.DepartmentDao;
import com.company.dao.EmployeeDao;
import com.company.dao.TaskDao;
import com.company.db.ConnectionFactory;
import com.company.view.CompanyView;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Scanner;

/** Лабораторна робота 11. Робота з реляційною базою даних через JDBC. */
public class CompanyMain {

    public static void main(String[] args) {
        ConnectionFactory factory;
        try {
            factory = ConnectionFactory.fromConfig();
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Не вдалося прочитати параметри з'єднання: " + e.getMessage());
            return;
        }

        // перевірка з'єднання
        try (Connection c = factory.getConnection()) {
            DatabaseMetaData meta = c.getMetaData();
            System.out.println("З'єднання встановлено: " + meta.getDatabaseProductName() + " "
                    + meta.getDatabaseProductVersion() + ", база " + c.getCatalog() + ", користувач " + factory.getUser());
        } catch (SQLException e) {
            System.out.println("Не вдалося з'єднатися з базою " + factory.getUrl() + ": " + e.getMessage());
            System.out.println("Перевірте, що сервер запущено і виконано скрипти з папки sql.");
            return;
        }

        new CompanyController(new DepartmentDao(factory), new EmployeeDao(factory), new TaskDao(factory),
                new CompanyView(), new Scanner(System.in, "UTF-8")).run();
    }
}
