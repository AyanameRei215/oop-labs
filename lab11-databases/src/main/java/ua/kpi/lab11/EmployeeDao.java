package ua.kpi.lab11;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDao {
    private static final String SELECT =
            "SELECT id, last_name, first_name, position, department_id FROM employees";

    private final Connection connection;

    public EmployeeDao(Connection connection) {
        this.connection = connection;
    }

    public List<Employee> findAll() throws SQLException {
        try (PreparedStatement st = connection.prepareStatement(SELECT + " ORDER BY id")) {
            return read(st);
        }
    }

    public List<Employee> findByDepartment(int departmentId) throws SQLException {
        try (PreparedStatement st = connection.prepareStatement(
                SELECT + " WHERE department_id = ? ORDER BY id")) {
            st.setInt(1, departmentId);
            return read(st);
        }
    }

    /** Завдання співробітника видаляються каскадно (ON DELETE CASCADE). */
    public boolean delete(int id) throws SQLException {
        try (PreparedStatement st = connection.prepareStatement("DELETE FROM employees WHERE id = ?")) {
            st.setInt(1, id);
            return st.executeUpdate() > 0;
        }
    }

    private List<Employee> read(PreparedStatement st) throws SQLException {
        List<Employee> result = new ArrayList<>();
        try (ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                result.add(new Employee(rs.getInt("id"), rs.getString("last_name"),
                        rs.getString("first_name"), rs.getString("position"),
                        rs.getInt("department_id")));
            }
        }
        return result;
    }
}
