package com.example.fooddelivery.dao;

import com.example.fooddelivery.model.AddOn;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for AddOn entity.
 * Note: AddOns don't have a standalone table; they could be in a separate table
 * or stored as JSON. For simplicity, we'll assume a separate addons table
 * linked to menu_items. But based on the schema provided, we don't have an addons table.
 * We'll store addons as a JSON string in menu_items or skip separate table.
 *
 * For MVP, we'll skip a separate AddOn table and handle add-ons as part of MenuItem
 * serialization. Since the provided schema doesn't include an addons table, we'll need
 * to either extend the schema or treat add-ons as transient.
 *
 * However, if we want to support add-ons as separate entities, we would need:
 * CREATE TABLE addons (addon_id INTEGER PRIMARY KEY, item_id INTEGER, name, price, description)
 *
 * For now, we'll use a separate table approach and assume we've added it manually.
 */
public class AddOnDAO extends BaseDAO<AddOn> {

    @Override
    protected AddOn mapRow(ResultSet rs) throws SQLException {
        AddOn addOn = new AddOn();
        addOn.setName(rs.getString("name"));
        addOn.setPrice(rs.getDouble("price"));
        addOn.setDescription(rs.getString("description"));
        return addOn;
    }

    /**
     * Get add-ons for a specific menu item.
     */
    public List<AddOn> getAddOnsByMenuItem(int itemId) throws SQLException {
        // Note: This assumes an 'addons' table exists with item_id foreign key.
        String sql = "SELECT * FROM addons WHERE item_id = ?";
        return findAll(sql, itemId);
    }

    /**
     * Add an add-on for a menu item.
     */
    public int addAddOn(int itemId, AddOn addOn) throws SQLException {
        // Table 'addons' assumed: item_id, name, price, description
        String sql = "INSERT INTO addons (item_id, name, price, description) VALUES (?, ?, ?, ?)";
        return insert(sql, itemId, addOn.getName(), addOn.getPrice(), addOn.getDescription());
    }

    /**
     * Delete all add-ons for a menu item (used when updating).
     */
    public boolean deleteAddOnsForItem(int itemId) throws SQLException {
        String sql = "DELETE FROM addons WHERE item_id = ?";
        int rows = delete(sql, itemId);
        return rows > 0;
    }
}
