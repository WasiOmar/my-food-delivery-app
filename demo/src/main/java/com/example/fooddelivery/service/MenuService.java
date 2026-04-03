package com.example.fooddelivery.service;

import com.example.fooddelivery.dao.MenuItemDAO;
import com.example.fooddelivery.dao.RestaurantDAO;
import com.example.fooddelivery.model.MenuItem;
import com.example.fooddelivery.model.Restaurant;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for menu-related operations.
 */
public class MenuService {
    private final MenuItemDAO menuItemDAO;
    private final RestaurantDAO restaurantDAO;

    public MenuService() {
        this.menuItemDAO = new MenuItemDAO();
        this.restaurantDAO = new RestaurantDAO();
    }

    /**
     * Get the menu for a specific restaurant.
     */
    public List<MenuItem> getRestaurantMenu(int restaurantId) throws SQLException {
        // Verify restaurant exists
        Restaurant restaurant = restaurantDAO.getRestaurantById(restaurantId);
        if (restaurant == null) {
            throw new IllegalArgumentException("Restaurant not found with ID: " + restaurantId);
        }

        // Get menu items with add-ons
        return menuItemDAO.getMenuByRestaurant(restaurantId);
    }

    /**
     * Add or update a menu item for a restaurant.
     */
    public boolean manageMenuItem(MenuItem menuItem) throws SQLException {
        // Validate restaurant
        Restaurant restaurant = restaurantDAO.getRestaurantById(menuItem.getRestaurantId());
        if (restaurant == null) {
            throw new IllegalArgumentException("Restaurant not found with ID: " + menuItem.getRestaurantId());
        }

        if (menuItem.getItemId() > 0) {
            // Update existing
            return menuItemDAO.updateMenuItem(menuItem);
        } else {
            // Add new
            int itemId = menuItemDAO.addMenuItem(menuItem);
            return itemId > 0;
        }
    }

    /**
     * Toggle availability of a menu item.
     */
    public boolean toggleItemAvailability(int itemId) throws SQLException {
        MenuItem item = menuItemDAO.getMenuItemById(itemId);
        if (item == null) {
            throw new IllegalArgumentException("Menu item not found with ID: " + itemId);
        }
        return menuItemDAO.toggleAvailability(itemId);
    }

    /**
     * Delete a menu item.
     */
    public boolean deleteMenuItem(int itemId) throws SQLException {
        return menuItemDAO.deleteMenuItem(itemId);
    }
}
