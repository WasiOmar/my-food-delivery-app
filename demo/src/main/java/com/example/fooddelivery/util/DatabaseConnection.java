package com.example.fooddelivery.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton class for managing SQLite database connection.
 * Handles connection creation, schema initialization, and cleanup.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private static final String DB_URL = "jdbc:sqlite:food_delivery.db";

    private DatabaseConnection() {
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            connect();
            initializeDatabase();
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
            throw new RuntimeException("Failed to load SQLite driver", e);
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    /**
     * Get singleton instance of DatabaseConnection.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Establish database connection.
     */
    private void connect() throws SQLException {
        this.connection = DriverManager.getConnection(DB_URL);
        this.connection.setAutoCommit(false); // Enable transaction management
    }

    /**
     * Get the database connection.
     */
    public Connection getConnection() throws SQLException {
        if (this.connection == null || this.connection.isClosed()) {
            connect();
        }
        return this.connection;
    }

    /**
     * Initialize database tables if they don't exist.
     */
    private void initializeDatabase() {
        try (Statement stmt = connection.createStatement()) {
            // Restaurants table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS restaurants (
                    restaurant_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    location TEXT NOT NULL,
                    cuisine_type TEXT,
                    phone_number TEXT,
                    opening_hours TEXT,
                    is_open BOOLEAN DEFAULT 1
                )
            """);

            // Menu Items table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS menu_items (
                    item_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    restaurant_id INTEGER,
                    name TEXT NOT NULL,
                    description TEXT,
                    price REAL NOT NULL,
                    available BOOLEAN DEFAULT 1,
                    FOREIGN KEY (restaurant_id) REFERENCES restaurants(restaurant_id)
                )
            """);

            // Add-ons table (for menu item customizations)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS addons (
                    item_id INTEGER,
                    name TEXT,
                    price REAL NOT NULL,
                    description TEXT,
                    FOREIGN KEY (item_id) REFERENCES menu_items(item_id)
                )
            """);

            // Users table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL,
                    is_admin BOOLEAN DEFAULT 0
                )
            """);
            // Add is_admin column if it doesn't exist (for existing DBs)
            try {
                stmt.execute("ALTER TABLE users ADD COLUMN is_admin BOOLEAN DEFAULT 0");
            } catch (SQLException e) {
                // Column may already exist
            }

            // Orders table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS orders (
                    order_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER,
                    restaurant_id INTEGER,
                    delivery_address TEXT NOT NULL,
                    total_amount REAL NOT NULL,
                    order_status TEXT DEFAULT 'Preparing',
                    payment_status TEXT DEFAULT 'Pending',
                    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (restaurant_id) REFERENCES restaurants(restaurant_id),
                    FOREIGN KEY (user_id) REFERENCES users(user_id)
                )
            """);

            // Order Items table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS order_items (
                    order_item_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id INTEGER,
                    item_id INTEGER,
                    quantity INTEGER DEFAULT 1,
                    FOREIGN KEY (order_id) REFERENCES orders(order_id),
                    FOREIGN KEY (item_id) REFERENCES menu_items(item_id)
                )
            """);

            // Payments table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS payments (
                    payment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id INTEGER,
                    amount REAL NOT NULL,
                    payment_status TEXT DEFAULT 'Pending',
                    payment_method TEXT,
                    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (order_id) REFERENCES orders(order_id)
                )
            """);

            connection.commit();
            System.out.println("Database schema initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Error initializing database schema: " + e.getMessage());
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    /**
     * Close the database connection.
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    /**
     * Get a new connection for transaction management.
     * Note: Returns the same singleton connection with auto-commit disabled.
     */
    public Connection getConnectionForTransaction() throws SQLException {
        Connection conn = getConnection();
        conn.setAutoCommit(false);
        return conn;
    }

    /**
     * Commit a transaction.
     */
    public void commit(Connection conn) throws SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.commit();
        }
    }

    /**
     * Rollback a transaction.
     */
    public void rollback(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.rollback();
                }
            } catch (SQLException e) {
                System.err.println("Error during rollback: " + e.getMessage());
            }
        }
    }

    /**
     * Add a shutdown hook to close connection on JVM exit.
     */
    public void addShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::closeConnection));
    }
}
