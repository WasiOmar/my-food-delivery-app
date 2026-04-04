package com.example.fooddelivery.dao;

import com.example.fooddelivery.model.User;
import java.sql.*;

/**
 * Data Access Object for User entity.
 */
public class UserDAO extends BaseDAO<User> {

    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setAdmin(rs.getBoolean("is_admin"));
        return user;
    }

    /**
     * Get user by ID.
     */
    public User getUserById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        return findById(sql, id);
    }

    /**
     * Get user by email.
     */
    public User getUserByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        return executeQuery(sql, rs -> {
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        }, email);
    }

    /**
     * Create a new user.
     */
    public int createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (name, email, password, is_admin) VALUES (?, ?, ?, ?)";
        return insert(sql, user.getName(), user.getEmail(), user.getPassword(), user.isAdmin());
    }

    /**
     * Update an existing user.
     */
    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE users SET name = ?, email = ?, password = ?, is_admin = ? WHERE user_id = ?";
        int rows = update(sql, user.getName(), user.getEmail(), user.getPassword(), user.isAdmin(), user.getUserId());
        return rows > 0;
    }

    /**
     * Delete a user.
     */
    public boolean deleteUser(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        int rows = delete(sql, id);
        return rows > 0;
    }
}
