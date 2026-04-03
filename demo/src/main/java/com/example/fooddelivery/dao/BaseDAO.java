package com.example.fooddelivery.dao;

import com.example.fooddelivery.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Base DAO providing common database operations.
 */
public abstract class BaseDAO<T> {
    protected final DatabaseConnection dbConnection;

    public BaseDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Get a database connection.
     */
    protected Connection getConnection() throws SQLException {
        return dbConnection.getConnection();
    }

    /**
     * Generate next ID for a table (using AUTOINCREMENT, but helper for convenience).
     */
    protected int generateId(String tableName, String idColumn) throws SQLException {
        String sql = "SELECT MAX(" + idColumn + ") as max_id FROM " + tableName;
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("max_id") + 1;
            }
            return 1;
        }
    }

    /**
     * Execute a query and return a single result.
     */
    protected <R> R executeQuery(String sql, ResultSetHandler<R> handler, Object... params) throws SQLException {
        try (PreparedStatement pstmt = prepareStatement(sql, params)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                return handler.handle(rs);
            }
        }
    }

    /**
     * Execute an update (INSERT, UPDATE, DELETE).
     */
    protected int executeUpdate(String sql, Object... params) throws SQLException {
        try (PreparedStatement pstmt = prepareStatement(sql, params)) {
            return pstmt.executeUpdate();
        }
    }

    /**
     * Prepare a statement with parameters.
     */
    private PreparedStatement prepareStatement(String sql, Object... params) throws SQLException {
        Connection conn = getConnection();
        PreparedStatement pstmt;
        if (params.length > 0) {
            pstmt = conn.prepareStatement(sql);
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
        } else {
            pstmt = conn.prepareStatement(sql);
        }
        return pstmt;
    }

    /**
     * Functional interface for handling ResultSet.
     */
    @FunctionalInterface
    public interface ResultSetHandler<R> {
        R handle(ResultSet rs) throws SQLException;
    }

    /**
     * Convert a ResultSet row to an entity (implemented by subclasses).
     */
    protected abstract T mapRow(ResultSet rs) throws SQLException;

    /**
     * Find all entities.
     */
    public List<T> findAll(String sql, Object... params) throws SQLException {
        return executeQuery(sql, rs -> {
            List<T> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        }, params);
    }

    /**
     * Find one entity by ID (assumes table has an _id column matching parameter).
     */
    public T findById(String sql, int id) throws SQLException {
        return executeQuery(sql, rs -> {
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        }, id);
    }

    /**
     * Insert an entity and return generated ID.
     */
    public int insert(String sql, Object... params) throws SQLException {
        Connection conn = getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
            return -1;
        }
    }

    /**
     * Update an entity.
     */
    public int update(String sql, Object... params) throws SQLException {
        return executeUpdate(sql, params);
    }

    /**
     * Delete by ID.
     */
    public int delete(String sql, int id) throws SQLException {
        return executeUpdate(sql, id);
    }
}
