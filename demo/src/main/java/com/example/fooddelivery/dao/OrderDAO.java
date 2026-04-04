package com.example.fooddelivery.dao;

import com.example.fooddelivery.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Order entity.
 * Supports transaction management via explicit Connection parameter.
 */
public class OrderDAO extends BaseDAO<Order> {

    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final RestaurantDAO restaurantDAO = new RestaurantDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected Order mapRow(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setRestaurantId(rs.getInt("restaurant_id"));
        order.setDeliveryAddress(rs.getString("delivery_address"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setOrderStatus(rs.getString("order_status"));
        order.setPaymentStatus(rs.getString("payment_status"));
        order.setOrderDate(rs.getString("order_date"));
        return order;
    }

    /**
     * Place an order with items within a transaction.
     * Caller must provide a connection with auto-commit disabled.
     *
     * @param conn Connection with auto-commit false
     * @param order Order entity (without orderId set)
     * @param items List of OrderItem (without orderItemId set)
     * @return generated orderId
     */
    public int placeOrder(Connection conn, Order order, List<OrderItem> items) throws SQLException {
        // Insert order
        String orderSql = """
            INSERT INTO orders (user_id, restaurant_id, delivery_address, total_amount, order_status, payment_status)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        PreparedStatement pstmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setInt(1, order.getUserId());
        pstmt.setInt(2, order.getRestaurantId());
        pstmt.setString(3, order.getDeliveryAddress());
        pstmt.setDouble(4, order.getTotalAmount());
        pstmt.setString(5, order.getOrderStatus());
        pstmt.setString(6, order.getPaymentStatus());

        int affected = pstmt.executeUpdate();
        if (affected == 0) {
            throw new SQLException("Creating order failed, no rows affected.");
        }

        try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
            if (generatedKeys.next()) {
                int orderId = generatedKeys.getInt(1);
                order.setOrderId(orderId);

                // Insert order items
                String itemSql = "INSERT INTO order_items (order_id, item_id, quantity) VALUES (?, ?, ?)";
                PreparedStatement itemStmt = conn.prepareStatement(itemSql);

                for (OrderItem item : items) {
                    itemStmt.setInt(1, orderId);
                    itemStmt.setInt(2, item.getItemId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.addBatch();
                }

                int[] batchResults = itemStmt.executeBatch();
                for (int result : batchResults) {
                    if (result == Statement.EXECUTE_FAILED) {
                        throw new SQLException("Failed to insert some order items.");
                    }
                }

                return orderId;
            } else {
                throw new SQLException("Creating order failed, no ID obtained.");
            }
        }
    }

    /**
     * Get order by ID with detailed item information.
     */
    public Order getOrderWithDetails(int orderId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        Order order = findById(sql, orderId);
        if (order == null) return null;

        // Load order items with menu item details
        String itemsSql = """
            SELECT oi.*, mi.* FROM order_items oi
            JOIN menu_items mi ON oi.item_id = mi.item_id
            WHERE oi.order_id = ?
        """;
        List<OrderItem> items = executeQuery(itemsSql, rs -> {
            List<OrderItem> list = new ArrayList<>();
            while (rs.next()) {
                OrderItem oi = new OrderItem();
                oi.setOrderItemId(rs.getInt("order_item_id"));
                oi.setOrderId(rs.getInt("order_id"));
                oi.setItemId(rs.getInt("item_id"));
                oi.setQuantity(rs.getInt("quantity"));

                // Build MenuItem object
                MenuItem mi = new MenuItem();
                mi.setItemId(rs.getInt("item_id"));
                mi.setRestaurantId(rs.getInt("restaurant_id"));
                mi.setName(rs.getString("name"));
                mi.setDescription(rs.getString("description"));
                mi.setPrice(rs.getDouble("price"));
                mi.setAvailable(rs.getBoolean("available"));
                oi.setMenuItem(mi);

                list.add(oi);
            }
            return list;
        }, orderId);

        order.setItems(items);

        // Add restaurant name
        Restaurant restaurant = restaurantDAO.getRestaurantById(order.getRestaurantId());
        if (restaurant != null) {
            order.setRestaurantName(restaurant.getName());
        }

        // Add user name
        User user = userDAO.getUserById(order.getUserId());
        if (user != null) {
            order.setUserName(user.getName());
        }

        return order;
    }

    /**
     * Get all orders for a user.
     * Includes items, restaurant name, and user name.
     */
    public List<Order> getOrdersByUser(int userId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE user_id = ?";
        List<Order> orders = findAll(sql, userId);

        // Populate full details for each order
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            // Load items
            List<OrderItem> items = getOrderItems(order.getOrderId());
            order.setItems(items);

            // Add restaurant name
            Restaurant restaurant = restaurantDAO.getRestaurantById(order.getRestaurantId());
            if (restaurant != null) {
                order.setRestaurantName(restaurant.getName());
            }

            // Add user name (should be same for all orders, but set anyway)
            User user = userDAO.getUserById(userId);
            if (user != null) {
                order.setUserName(user.getName());
            }

            // Replace with enriched order
            orders.set(i, order);
        }

        return orders;
    }

    /**
     * Get all orders for a restaurant.
     */
    public List<Order> getOrdersByRestaurant(int restaurantId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE restaurant_id = ?";
        List<Order> orders = findAll(sql, restaurantId);

        // Add user names
        for (Order order : orders) {
            User user = userDAO.getUserById(order.getUserId());
            if (user != null) {
                order.setUserName(user.getName());
            }
        }

        return orders;
    }

    /**
     * Update order status.
     */
    public boolean updateOrderStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";
        int rows = update(sql, status, orderId);
        return rows > 0;
    }

    /**
     * Update order payment status.
     */
    public boolean updatePaymentStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET payment_status = ? WHERE order_id = ?";
        int rows = update(sql, status, orderId);
        return rows > 0;
    }

    /**
     * Get order items for an order.
     */
    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        String sql = """
            SELECT oi.*, mi.* FROM order_items oi
            JOIN menu_items mi ON oi.item_id = mi.item_id
            WHERE oi.order_id = ?
        """;
        return executeQuery(sql, rs -> {
            List<OrderItem> list = new ArrayList<>();
            while (rs.next()) {
                OrderItem oi = new OrderItem();
                oi.setOrderItemId(rs.getInt("order_item_id"));
                oi.setOrderId(rs.getInt("order_id"));
                oi.setItemId(rs.getInt("item_id"));
                oi.setQuantity(rs.getInt("quantity"));

                MenuItem mi = new MenuItem();
                mi.setItemId(rs.getInt("item_id"));
                mi.setName(rs.getString("name"));
                mi.setPrice(rs.getDouble("price"));
                oi.setMenuItem(mi);

                list.add(oi);
            }
            return list;
        }, orderId);
    }

    /**
     * Get basic order by ID (without items). Use getOrderWithDetails for full info.
     */
    public Order getOrderById(int orderId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        return findById(sql, orderId);
    }

    /**
     * Get pending orders that are paid but not yet delivered.
     * Used by admin to approve orders for delivery.
     */
    public List<Order> getPendingOrders() throws SQLException {
        String sql = "SELECT * FROM orders WHERE payment_status = 'Completed' AND order_status != 'Delivered'";
        return executeQuery(sql, rs -> {
            List<Order> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        });
    }
}
