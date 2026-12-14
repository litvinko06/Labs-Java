package com.company.dao;

import com.company.model.Department;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DepartmentDaoTest {

    private DepartmentDao departments;

    @BeforeEach
    void setUp() throws Exception {
        departments = new DepartmentDao(TestDatabase.create());
    }

    @Test
    void findAllTrimsCharColumns() throws Exception {
        List<Department> all = departments.findAll();
        assertEquals(4, all.size());
        assertEquals("Відділ розробки", all.get(1).name());
        assertNull(all.get(3).phone());
    }

    @Test
    void findById() throws Exception {
        assertEquals("Відділ кадрів", departments.findById(4).orElseThrow().name());
        assertTrue(departments.findById(5).isEmpty());
    }
}
