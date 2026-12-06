package com.ems.app.dao;

import com.ems.app.config.DbConnection;
import com.ems.app.model.UserAccount;
import com.ems.app.model.UserAccount.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserAccountDAO {

    // ===== INSERT =====
    public void insert(UserAccount user) throws SQLException {
        String sql = "INSERT INTO user_account " +
                     "(username, password, role, employee_id, is_active) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name());

            if (user.getEmployeeId() != null) {
                stmt.setInt(4, user.getEmployeeId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }

            stmt.setBoolean(5, user.isActive());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserting user account failed, no rows affected.");
            }

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    user.setUserId(generatedId);
                }
            }
        }
    }

    // ===== UPDATE =====
    public void update(UserAccount user) throws SQLException {
        String sql = "UPDATE user_account SET " +
                     "username = ?, " +
                     "password = ?, " +
                     "role = ?, " +
                     "employee_id = ?, " +
                     "is_active = ? " +
                     "WHERE user_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name());

            if (user.getEmployeeId() != null) {
                stmt.setInt(4, user.getEmployeeId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }

            stmt.setBoolean(5, user.isActive());
            stmt.setInt(6, user.getUserId());

            stmt.executeUpdate();
        }
    }

    // ===== DELETE =====
    public void delete(int userId) throws SQLException {
        String sql = "DELETE FROM user_account WHERE user_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }

    // ===== FIND BY ID =====
    public UserAccount findById(int userId) throws SQLException {
        String sql = "SELECT user_id, username, password, role, employee_id, is_active, created_at " +
                     "FROM user_account WHERE user_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUserAccount(rs);
                } else {
                    return null;
                }
            }
        }
    }

    // ===== FIND ALL =====
    public List<UserAccount> findAll() throws SQLException {
        String sql = "SELECT user_id, username, password, role, employee_id, is_active, created_at " +
                     "FROM user_account ORDER BY username ASC";

        List<UserAccount> list = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                UserAccount user = mapRowToUserAccount(rs);
                list.add(user);
            }
        }

        return list;
    }

    // ===== FIND BY USERNAME =====
    public UserAccount findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password, role, employee_id, is_active, created_at " +
                     "FROM user_account WHERE username = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUserAccount(rs);
                } else {
                    return null;
                }
            }
        }
    }

    // ===== AUTHENTICATE (برای LoginDialog) =====
    // توجه: در دنیای واقعی باید پسورد هش شود؛ اینجا برای پروژه ساده از plain text استفاده می‌کنیم.
    public UserAccount authenticate(String username, String password) throws SQLException {
        String sql = "SELECT user_id, username, password, role, employee_id, is_active, created_at " +
                     "FROM user_account " +
                     "WHERE username = ? AND password = ? AND is_active = TRUE";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUserAccount(rs);
                } else {
                    return null; // لاگین ناموفق
                }
            }
        }
    }

    // ===== Mapper =====
    private UserAccount mapRowToUserAccount(ResultSet rs) throws SQLException {
        UserAccount user = new UserAccount();

        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));

        String roleStr = rs.getString("role");
        if (roleStr != null) {
            try {
                user.setRole(Role.valueOf(roleStr));
            } catch (IllegalArgumentException ex) {
                // اگر مقدار غیرمنتظره باشد، به طور پیش‌فرض USER
                user.setRole(Role.USER);
            }
        } else {
            user.setRole(Role.USER);
        }

        int empId = rs.getInt("employee_id");
        if (rs.wasNull()) {
            user.setEmployeeId(null);
        } else {
            user.setEmployeeId(empId);
        }

        user.setActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getTimestamp("created_at"));

        return user;
    }
}
