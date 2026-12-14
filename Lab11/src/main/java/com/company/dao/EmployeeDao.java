package com.company.dao;

import com.company.db.ConnectionFactory;
import com.company.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Доступ до таблиці employee. Усі запити — через PreparedStatement (захист від SQL-ін'єкцій). */
public class EmployeeDao {

    private static final String SELECT = "SELECT e.employee_id, e.last_name, e.first_name, e.position, "
            + "e.department_id, d.name AS department_name "
            + "FROM employee e JOIN department d ON d.department_id = e.department_id ";

    private static final String SELECT_ALL = SELECT + "ORDER BY e.employee_id";
    private static final String SELECT_BY_DEPARTMENT = SELECT + "WHERE e.department_id = ? ORDER BY e.last_name";
    private static final String SELECT_BY_ID = SELECT + "WHERE e.employee_id = ?";
    private static final String DELETE_TASKS = "DELETE FROM task WHERE employee_id = ?";
    private static final String DELETE_EMPLOYEE = "DELETE FROM employee WHERE employee_id = ?";

    private final ConnectionFactory factory;

    public EmployeeDao(ConnectionFactory factory) {
        this.factory = factory;
    }

    /** Список усіх співробітників. */
    public List<Employee> findAll() throws SQLException {
        try (Connection c = factory.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            return mapAll(rs);
        }
    }

    /** Співробітники зазначеного відділу. */
    public List<Employee> findByDepartment(int departmentId) throws SQLException {
        try (Connection c = factory.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BY_DEPARTMENT)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return mapAll(rs);
            }
        }
    }

    public Optional<Employee> findById(int id) throws SQLException {
        try (Connection c = factory.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    /**
     * Видаляє співробітника разом з його завданнями в одній транзакції:
     * або видаляється все, або (у разі помилки) нічого.
     *
     * @return кількість видалених завдань або -1, якщо співробітника не знайдено
     */
    public int delete(int employeeId) throws SQLException {
        try (Connection c = factory.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement deleteTasks = c.prepareStatement(DELETE_TASKS);
                 PreparedStatement deleteEmployee = c.prepareStatement(DELETE_EMPLOYEE)) {
                deleteTasks.setInt(1, employeeId);
                int tasks = deleteTasks.executeUpdate();         // спершу дочірні рядки (зовнішній ключ)
                deleteEmployee.setInt(1, employeeId);
                int employees = deleteEmployee.executeUpdate();
                if (employees == 0) {
                    c.rollback();                                 // такого співробітника немає — нічого не змінюємо
                    return -1;
                }
                c.commit();
                return tasks;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static List<Employee> mapAll(ResultSet rs) throws SQLException {
        List<Employee> result = new ArrayList<>();
        while (rs.next()) {
            result.add(map(rs));
        }
        return result;
    }

    private static Employee map(ResultSet rs) throws SQLException {
        return new Employee(rs.getInt("employee_id"), rs.getString("last_name"), rs.getString("first_name"),
                rs.getString("position"), rs.getInt("department_id"), rs.getString("department_name").trim());
    }
}
