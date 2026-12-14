package com.company.controller;

import com.company.dao.DepartmentDao;
import com.company.dao.EmployeeDao;
import com.company.dao.TaskDao;
import com.company.dao.TestDatabase;
import com.company.db.ConnectionFactory;
import com.company.view.CompanyView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class CompanyControllerTest {

    private ConnectionFactory factory;

    @BeforeEach
    void setUp() throws Exception {
        factory = TestDatabase.create();
    }

    private String run(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        new CompanyController(new DepartmentDao(factory), new EmployeeDao(factory), new TaskDao(factory),
                new CompanyView(out), new Scanner(input)).run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void wrongMenuItemAndWrongNumberAreReported() {
        String out = run("9\n3\nабв\n-1\n2\n0\n");
        assertTrue(out.contains(CompanyView.WRONG_MENU));
        assertTrue(out.contains(CompanyView.WRONG_NUMBER));
        assertTrue(out.contains("Співробітники відділу «Відділ розробки»"));
        assertTrue(out.contains(CompanyView.BYE));
    }

    @Test
    void addTaskThenListEmployeeTasks() throws Exception {
        String out = run("4\n8\n\nОрганізувати тімбілдинг\n5\n8\n0\n");
        assertTrue(out.contains("Опис завдання не може бути порожнім"));
        assertTrue(out.contains("додано співробітнику Лисенко Ірина"));
        assertEquals(2, new TaskDao(factory).findByEmployee(8).size());
    }

    @Test
    void deleteRequiresConfirmation() throws Exception {
        String out = run("6\n5\nні\n6\n5\nтак\n0\n");
        assertTrue(out.contains("Видалення скасовано."));
        assertTrue(out.contains("видалено завдань: 1"));
        assertTrue(new EmployeeDao(factory).findById(5).isEmpty());
    }
}
