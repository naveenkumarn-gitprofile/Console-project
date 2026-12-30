
package com.banking.dao;

import com.banking.constants.UserRole;
import com.banking.constants.UserStatus;
import com.banking.model.User;
import com.banking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {

    // Save user
    public User save(User user) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            return save(connection, user);
        }
    }

    // Save user using existing connection
    public User save(Connection connection, User user) throws SQLException {

        String sql = "INSERT INTO users "
                + "(full_name, email, mobile_number, password_hash, role, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getMobileNumber());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getRole().name());
            ps.setString(6, user.getStatus().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    user.setUserId(rs.getLong(1));
                } else {
                    throw new SQLException(
                            "Failed to retrieve generated user ID");
                }
            }
        }

        return findById(connection, user.getUserId())
                .orElseThrow(() ->
                        new SQLException("Saved user could not be retrieved"));
    }

    // Find user by ID
    public Optional<User> findById(Long userId) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            return findById(connection, userId);
        }
    }

    private Optional<User> findById(
            Connection connection, Long userId) throws SQLException {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }
        }
    }

    // Find user by email
    public Optional<User> findByEmail(String email) throws SQLException {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }
        }
    }

    // Find all users
    public List<User> findAll() throws SQLException {

        String sql = "SELECT * FROM users";

        List<User> users = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }

        return users;
    }

    // Convert ResultSet into User object
    private User mapRow(ResultSet rs) throws SQLException {

        User user = new User();

        user.setUserId(rs.getLong("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setMobileNumber(rs.getString("mobile_number"));
        user.setPasswordHash(rs.getString("password_hash"));

        user.setRole(
                UserRole.valueOf(rs.getString("role")));

        user.setStatus(
                UserStatus.valueOf(rs.getString("status")));

        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");

        user.setCreatedAt(
                createdAt != null ? createdAt.toLocalDateTime() : null);

        user.setUpdatedAt(
                updatedAt != null ? updatedAt.toLocalDateTime() : null);

        return user;
    }
}
