package ua.kpi.lab11;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDao {
    private static final String SELECT = "SELECT id, description, employee_id FROM tasks";

    private final Connection connection;

    public TaskDao(Connection connection) {
        this.connection = connection;
    }

    public List<Task> findAll() throws SQLException {
        try (PreparedStatement st = connection.prepareStatement(SELECT + " ORDER BY id")) {
            return read(st);
        }
    }

    public List<Task> findByEmployee(int employeeId) throws SQLException {
        try (PreparedStatement st = connection.prepareStatement(
                SELECT + " WHERE employee_id = ? ORDER BY id")) {
            st.setInt(1, employeeId);
            return read(st);
        }
    }

    public void add(String description, int employeeId) throws SQLException {
        try (PreparedStatement st = connection.prepareStatement(
                "INSERT INTO tasks (description, employee_id) VALUES (?, ?)")) {
            st.setString(1, description);
            st.setInt(2, employeeId);
            st.executeUpdate();
        }
    }

    private List<Task> read(PreparedStatement st) throws SQLException {
        List<Task> result = new ArrayList<>();
        try (ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                result.add(new Task(rs.getInt("id"), rs.getString("description"),
                        rs.getInt("employee_id")));
            }
        }
        return result;
    }
}
