package com.company.dao;

import com.company.db.ConnectionFactory;
import com.company.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeDaoTest {

    private EmployeeDao employees;
    private TaskDao tasks;

    @BeforeEach
    void setUp() throws Exception {
        ConnectionFactory factory = TestDatabase.create();
        employees = new EmployeeDao(factory);
        tasks = new TaskDao(factory);
    }

    @Test
    void findAllReturnsEveryEmployeeWithDepartmentName() throws Exception {
        List<Employee> all = employees.findAll();
        assertEquals(8, all.size());
        Employee first = all.get(0);
        assertEquals("Шевчук", first.lastName());
        assertEquals("Бухгалтерія", first.departmentName());
    }

    @Test
    void optionalPositionIsNull() throws Exception {
        assertNull(employees.findById(7).orElseThrow().position());
    }

    @Test
    void findByDepartmentReturnsOnlyThatDepartmentSortedByLastName() throws Exception {
        List<Employee> dev = employees.findByDepartment(2);
        assertEquals(List.of("Бондаренко", "Коваленко", "Ткаченко"),
                dev.stream().map(Employee::lastName).toList());
        assertTrue(dev.stream().allMatch(e -> e.departmentId() == 2));
    }

    @Test
    void findByUnknownDepartmentIsEmpty() throws Exception {
        assertTrue(employees.findByDepartment(99).isEmpty());
    }

    @Test
    void findByIdOfMissingEmployeeIsEmpty() throws Exception {
        assertTrue(employees.findById(100).isEmpty());
    }

    @Test
    void deleteRemovesEmployeeAndHisTasks() throws Exception {
        assertEquals(2, employees.delete(4));          // у Бондаренко 2 завдання
        assertTrue(employees.findById(4).isEmpty());
        assertTrue(tasks.findByEmployee(4).isEmpty());
        assertEquals(7, tasks.findAll().size());
        assertEquals(7, employees.findAll().size());
    }

    @Test
    void deleteMissingEmployeeChangesNothing() throws Exception {
        assertEquals(-1, employees.delete(100));
        assertEquals(8, employees.findAll().size());
        assertEquals(9, tasks.findAll().size());
    }
}
