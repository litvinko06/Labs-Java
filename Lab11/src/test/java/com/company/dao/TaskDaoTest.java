package com.company.dao;

import com.company.db.ConnectionFactory;
import com.company.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskDaoTest {

    private TaskDao tasks;

    @BeforeEach
    void setUp() throws Exception {
        ConnectionFactory factory = TestDatabase.create();
        tasks = new TaskDao(factory);
    }

    @Test
    void findAllReturnsTasksWithEmployeeNames() throws Exception {
        List<Task> all = tasks.findAll();
        assertEquals(9, all.size());
        assertEquals("Шевчук Олена", all.get(0).employeeName());
    }

    @Test
    void findByEmployee() throws Exception {
        List<Task> list = tasks.findByEmployee(4);
        assertEquals(2, list.size());
        assertTrue(list.stream().allMatch(t -> t.employeeId() == 4));
    }

    @Test
    void addReturnsGeneratedKeyAndStoresTask() throws Exception {
        int id = tasks.add(6, "  Скласти тест-план  ");
        assertTrue(id > 9);
        List<Task> list = tasks.findByEmployee(6);
        assertEquals(2, list.size());
        assertEquals("Скласти тест-план", list.get(1).description());   // пробіли обрізано
        assertEquals(id, list.get(1).id());
    }

    @Test
    void addToMissingEmployeeViolatesForeignKey() {
        assertThrows(SQLException.class, () -> tasks.add(100, "Завдання"));
    }

    @Test
    void addRejectsBlankAndTooLongDescription() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> tasks.add(1, "   "));
        assertThrows(IllegalArgumentException.class, () -> tasks.add(1, null));
        assertThrows(IllegalArgumentException.class, () -> tasks.add(1, "а".repeat(51)));
        assertEquals(9, tasks.findAll().size());
    }

    @Test
    void descriptionOfExactly50CharsIsAccepted() throws Exception {
        tasks.add(1, "б".repeat(50));
        assertEquals(10, tasks.findAll().size());
    }

    @Test
    void sqlInjectionIsStoredAsPlainText() throws Exception {
        String attack = "x'); DELETE FROM task; --";
        tasks.add(2, attack);
        assertEquals(10, tasks.findAll().size());
        assertEquals(attack, tasks.findByEmployee(2).get(1).description());
    }
}
