package com.example.fooddelivery.service;

import com.example.fooddelivery.dao.RestaurantDAO;
import com.example.fooddelivery.dao.MenuItemDAO;
import com.example.fooddelivery.model.Restaurant;
import com.example.fooddelivery.model.MenuItem;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for restaurant-related operations.
 */
public class RestaurantService {
    private final RestaurantDAO restaurantDAO;
    private final MenuItemDAO menuItemDAO;

    public RestaurantService() {
        this.restaurantDAO = new RestaurantDAO();
        this.menuItemDAO = new MenuItemDAO();
    }

    /**
     * Get nearby restaurants based on delivery address.
     * Filters by location using a simple LIKE query.
     */
    public List<Restaurant> getNearbyRestaurants(String deliveryAddress) throws SQLException {
        if (deliveryAddress != null && !deliveryAddress.trim().isEmpty()) {
            return restaurantDAO.getRestaurantsByLocation(deliveryAddress);
        }
        return restaurantDAO.getAllRestaurants();
    }

    /**
     * Register a new restaurant.
     */
    public boolean registerRestaurant(Restaurant restaurant) throws SQLException {
        // Validate required fields
        if (restaurant.getName() == null || restaurant.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Restaurant name is required");
        }
        if (restaurant.getLocation() == null || restaurant.getLocation().trim().isEmpty()) {
            throw new IllegalArgumentException("Restaurant location is required");
        }

        int generatedId = restaurantDAO.addRestaurant(restaurant);
        return generatedId > 0;
    }

    /**
     * Get restaurant details including menu.
     */
    public Restaurant getRestaurantDetails(int restaurantId) throws SQLException {
        Restaurant restaurant = restaurantDAO.getRestaurantById(restaurantId);
        if (restaurant == null) {
            throw new IllegalArgumentException("Restaurant not found with ID: " + restaurantId);
        }

        // Attach menu items
        List<MenuItem> menu = menuItemDAO.getMenuByRestaurant(restaurantId);
        // Note: MenuItem itself doesn't have add-ons automatically loaded unless we call getMenuByRestaurant
        // But getRestaurantDetails just returns restaurant; menu is separate endpoint.
        return restaurant;
    }

    /**
     * Update restaurant information.
     */
    public boolean updateRestaurant(Restaurant restaurant) throws SQLException {
        if (restaurant.getRestaurantId() <= 0) {
            throw new IllegalArgumentException("Invalid restaurant ID");
        }
        return restaurantDAO.updateRestaurant(restaurant);
    }

    /**
     * Set restaurant availability.
     */
    public boolean setRestaurantAvailability(int restaurantId, boolean isOpen) throws SQLException {
        Restaurant restaurant = restaurantDAO.getRestaurantById(restaurantId);
        if (restaurant == null) {
            throw new IllegalArgumentException("Restaurant not found");
        }
        restaurant.setOpen(isOpen);
        return restaurantDAO.updateRestaurant(restaurant);
    }
}
