package com.example.fooddelivery.service;

import com.example.fooddelivery.dao.UserDAO;
import com.example.fooddelivery.dao.OrderDAO;
import com.example.fooddelivery.model.User;
import com.example.fooddelivery.model.Order;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for user-related operations.
 */
public class UserService {
    private final UserDAO userDAO;
    private final OrderDAO orderDAO;

    public UserService() {
        this.userDAO = new UserDAO();
        this.orderDAO = new OrderDAO();
    }

    /**
     * Register a new user.
     */
    public int registerUser(User user) throws SQLException {
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("User name is required");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }

        // Check if email already exists
        User existing = userDAO.getUserByEmail(user.getEmail());
        if (existing != null) {
            throw new IllegalArgumentException("Email already registered");
        }

        return userDAO.createUser(user);
    }

    /**
     * Authenticate user with email and password.
     */
    public User authenticateUser(String email, String password) throws SQLException {
        User user = userDAO.getUserByEmail(email);
        if (user == null) {
            return null;
        }
        if (!user.getPassword().equals(password)) {
            return null;
        }
        return user;
    }

    /**
     * Get user profile with order history.
     */
    public User getUserProfile(int userId) throws SQLException {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        // Load order history
        List<Order> orders = orderDAO.getOrdersByUser(userId);
        user.setOrderHistory(orders);

        return user;
    }

    /**
     * Get user by ID.
     */
    public User getUserById(int userId) throws SQLException {
        return userDAO.getUserById(userId);
    }
}
