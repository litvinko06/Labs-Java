package com.company.dao;

import com.company.db.ConnectionFactory;
import com.company.model.Department;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Доступ до таблиці department. */
public class DepartmentDao {

    private static final String SELECT_ALL =
            "SELECT department_id, name, phone FROM department ORDER BY department_id";
    private static final String SELECT_BY_ID =
            "SELECT department_id, name, phone FROM department WHERE department_id = ?";

    private final ConnectionFactory factory;

    public DepartmentDao(ConnectionFactory factory) {
        this.factory = factory;
    }

    public List<Department> findAll() throws SQLException {
        try (Connection c = factory.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            List<Department> result = new ArrayList<>();
            while (rs.next()) {
                result.add(map(rs));
            }
            return result;
        }
    }

    public Optional<Department> findById(int id) throws SQLException {
        try (Connection c = factory.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    private static Department map(ResultSet rs) throws SQLException {
        String phone = rs.getString("phone");
        return new Department(rs.getInt("department_id"), rs.getString("name").trim(),
                phone == null ? null : phone.trim());   // CHAR доповнюється пробілами — обрізаємо
    }
}
