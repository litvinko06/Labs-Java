package com.company.dao;

import com.company.db.ConnectionFactory;
import com.company.model.Task;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Доступ до таблиці task. */
public class TaskDao {

    public static final int MAX_DESCRIPTION = 50;   // VARCHAR(50) у моделі

    private static final String SELECT = "SELECT t.task_id, t.description, t.employee_id, "
            + "CONCAT(e.last_name, ' ', e.first_name) AS employee_name "
            + "FROM task t JOIN employee e ON e.employee_id = t.employee_id ";

    private static final String SELECT_ALL = SELECT + "ORDER BY t.task_id";
    private static final String SELECT_BY_EMPLOYEE = SELECT + "WHERE t.employee_id = ? ORDER BY t.task_id";
    private static final String INSERT = "INSERT INTO task (description, employee_id) VALUES (?, ?)";

    private final ConnectionFactory factory;

    public TaskDao(ConnectionFactory factory) {
        this.factory = factory;
    }

    /** Список усіх завдань. */
    public List<Task> findAll() throws SQLException {
        try (Connection c = factory.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            return mapAll(rs);
        }
    }

    /** Завдання зазначеного співробітника. */
    public List<Task> findByEmployee(int employeeId) throws SQLException {
        try (Connection c = factory.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BY_EMPLOYEE)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                return mapAll(rs);
            }
        }
    }

    /**
     * Додає завдання співробітнику.
     *
     * @return номер (ключ) нового завдання, згенерований базою
     * @throws IllegalArgumentException якщо опис порожній або довший за 50 символів
     * @throws SQLException             зокрема, якщо співробітника не існує (порушення зовнішнього ключа)
     */
    public int add(int employeeId, String description) throws SQLException {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Опис завдання не може бути порожнім");
        }
        String text = description.trim();
        if (text.length() > MAX_DESCRIPTION) {
            throw new IllegalArgumentException("Опис завдання довший за " + MAX_DESCRIPTION + " символів");
        }
        try (Connection c = factory.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, text);
            ps.setInt(2, employeeId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("База не повернула номер нового завдання");
                }
                return keys.getInt(1);
            }
        }
    }

    private static List<Task> mapAll(ResultSet rs) throws SQLException {
        List<Task> result = new ArrayList<>();
        while (rs.next()) {
            result.add(new Task(rs.getInt("task_id"), rs.getString("description"),
                    rs.getInt("employee_id"), rs.getString("employee_name")));
        }
        return result;
    }
}
