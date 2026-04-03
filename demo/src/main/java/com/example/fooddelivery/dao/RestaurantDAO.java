package com.example.fooddelivery.dao;

import com.example.fooddelivery.model.Restaurant;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Restaurant entity.
 */
public class RestaurantDAO extends BaseDAO<Restaurant> {

    @Override
    protected Restaurant mapRow(ResultSet rs) throws SQLException {
        Restaurant r = new Restaurant();
        r.setRestaurantId(rs.getInt("restaurant_id"));
        r.setName(rs.getString("name"));
        r.setLocation(rs.getString("location"));
        r.setCuisineType(rs.getString("cuisine_type"));
        r.setPhoneNumber(rs.getString("phone_number"));
        r.setOpeningHours(rs.getString("opening_hours"));
        r.setOpen(rs.getBoolean("is_open"));
        return r;
    }

    /**
     * Get all restaurants.
     */
    public List<Restaurant> getAllRestaurants() throws SQLException {
        String sql = "SELECT * FROM restaurants";
        return findAll(sql);
    }

    /**
     * Get restaurant by ID.
     */
    public Restaurant getRestaurantById(int id) throws SQLException {
        String sql = "SELECT * FROM restaurants WHERE restaurant_id = ?";
        return findById(sql, id);
    }

    /**
     * Get restaurants by location (simple LIKE search).
     */
    public List<Restaurant> getRestaurantsByLocation(String location) throws SQLException {
        String sql = "SELECT * FROM restaurants WHERE location LIKE ?";
        String likePattern = "%" + location + "%";
        return findAll(sql, likePattern);
    }

    /**
     * Add a new restaurant.
     */
    public int addRestaurant(Restaurant restaurant) throws SQLException {
        String sql = """
            INSERT INTO restaurants (name, location, cuisine_type, phone_number, opening_hours, is_open)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        return insert(sql,
            restaurant.getName(),
            restaurant.getLocation(),
            restaurant.getCuisineType(),
            restaurant.getPhoneNumber(),
            restaurant.getOpeningHours(),
            restaurant.isOpen()
        );
    }

    /**
     * Update an existing restaurant.
     */
    public boolean updateRestaurant(Restaurant restaurant) throws SQLException {
        String sql = """
            UPDATE restaurants
            SET name = ?, location = ?, cuisine_type = ?, phone_number = ?, opening_hours = ?, is_open = ?
            WHERE restaurant_id = ?
        """;
        int rows = update(sql,
            restaurant.getName(),
            restaurant.getLocation(),
            restaurant.getCuisineType(),
            restaurant.getPhoneNumber(),
            restaurant.getOpeningHours(),
            restaurant.isOpen(),
            restaurant.getRestaurantId()
        );
        return rows > 0;
    }

    /**
     * Delete a restaurant.
     */
    public boolean deleteRestaurant(int id) throws SQLException {
        String sql = "DELETE FROM restaurants WHERE restaurant_id = ?";
        int rows = delete(sql, id);
        return rows > 0;
    }
}
