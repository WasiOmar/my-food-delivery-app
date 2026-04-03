package com.example.fooddelivery.dao;

import com.example.fooddelivery.model.AddOn;
import com.example.fooddelivery.model.MenuItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for MenuItem entity.
 */
public class MenuItemDAO extends BaseDAO<MenuItem> {

    private final AddOnDAO addOnDAO = new AddOnDAO();

    @Override
    protected MenuItem mapRow(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem();
        item.setItemId(rs.getInt("item_id"));
        item.setRestaurantId(rs.getInt("restaurant_id"));
        item.setName(rs.getString("name"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getDouble("price"));
        item.setAvailable(rs.getBoolean("available"));
        return item;
    }

    /**
     * Get menu items for a restaurant, including add-ons.
     */
    public List<MenuItem> getMenuByRestaurant(int restaurantId) throws SQLException {
        String sql = "SELECT * FROM menu_items WHERE restaurant_id = ?";
        List<MenuItem> items = findAll(sql, restaurantId);

        // Load add-ons for each item
        for (MenuItem item : items) {
            List<AddOn> addOns = addOnDAO.getAddOnsByMenuItem(item.getItemId());
            item.setAddOns(addOns);
        }

        return items;
    }

    /**
     * Get menu item by ID, with add-ons.
     */
    public MenuItem getMenuItemById(int id) throws SQLException {
        String sql = "SELECT * FROM menu_items WHERE item_id = ?";
        MenuItem item = findById(sql, id);
        if (item != null) {
            List<AddOn> addOns = addOnDAO.getAddOnsByMenuItem(item.getItemId());
            item.setAddOns(addOns);
        }
        return item;
    }

    /**
     * Add a new menu item.
     */
    public int addMenuItem(MenuItem item) throws SQLException {
        String sql = """
            INSERT INTO menu_items (restaurant_id, name, description, price, available)
            VALUES (?, ?, ?, ?, ?)
        """;
        int itemId = insert(sql,
            item.getRestaurantId(),
            item.getName(),
            item.getDescription(),
            item.getPrice(),
            item.isAvailable()
        );

        // Add add-ons if present
        if (item.getAddOns() != null && !item.getAddOns().isEmpty()) {
            for (AddOn addOn : item.getAddOns()) {
                addOnDAO.addAddOn(itemId, addOn);
            }
        }

        return itemId;
    }

    /**
     * Update a menu item (including add-ons).
     */
    public boolean updateMenuItem(MenuItem item) throws SQLException {
        String sql = """
            UPDATE menu_items
            SET restaurant_id = ?, name = ?, description = ?, price = ?, available = ?
            WHERE item_id = ?
        """;
        int rows = update(sql,
            item.getRestaurantId(),
            item.getName(),
            item.getDescription(),
            item.getPrice(),
            item.isAvailable(),
            item.getItemId()
        );

        if (rows > 0 && item.getAddOns() != null) {
            // Remove existing add-ons and re-add
            addOnDAO.deleteAddOnsForItem(item.getItemId());
            for (AddOn addOn : item.getAddOns()) {
                addOnDAO.addAddOn(item.getItemId(), addOn);
            }
        }

        return rows > 0;
    }

    /**
     * Delete a menu item.
     */
    public boolean deleteMenuItem(int id) throws SQLException {
        // Delete add-ons first
        addOnDAO.deleteAddOnsForItem(id);

        String sql = "DELETE FROM menu_items WHERE item_id = ?";
        int rows = delete(sql, id);
        return rows > 0;
    }

    /**
     * Toggle availability of a menu item.
     */
    public boolean toggleAvailability(int itemId) throws SQLException {
        MenuItem item = getMenuItemById(itemId);
        if (item == null) return false;

        String sql = "UPDATE menu_items SET available = ? WHERE item_id = ?";
        int rows = update(sql, !item.isAvailable(), itemId);
        return rows > 0;
    }
}
