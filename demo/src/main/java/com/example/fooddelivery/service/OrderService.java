package com.example.fooddelivery.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.example.fooddelivery.dao.MenuItemDAO;
import com.example.fooddelivery.dao.OrderDAO;
import com.example.fooddelivery.dao.PaymentDAO;
import com.example.fooddelivery.dao.RestaurantDAO;
import com.example.fooddelivery.dao.UserDAO;
import com.example.fooddelivery.model.MenuItem;
import com.example.fooddelivery.model.Order;
import com.example.fooddelivery.model.OrderConfirmation;
import com.example.fooddelivery.model.OrderItem;
import com.example.fooddelivery.model.OrderStatusResponse;
import com.example.fooddelivery.model.Restaurant;
import com.example.fooddelivery.model.User;
import com.example.fooddelivery.util.DatabaseConnection;

/**
 * Service layer for order-related operations.
 * Handles order placement with transaction management.
 */
public class OrderService {
    private final OrderDAO orderDAO;
    private final MenuItemDAO menuItemDAO;
    private final RestaurantDAO restaurantDAO;
    private final PaymentDAO paymentDAO;
    private final UserDAO userDAO;
    private final DatabaseConnection dbConnection;

    public OrderService() {
        this.orderDAO = new OrderDAO();
        this.menuItemDAO = new MenuItemDAO();
        this.restaurantDAO = new RestaurantDAO();
        this.paymentDAO = new PaymentDAO();
        this.userDAO = new UserDAO();
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Place an order with transaction management.
     * Creates order, order_items, and optionally creates a payment record.
     */
    public OrderConfirmation placeOrder(Order order, List<Integer> itemIds, List<Integer> quantities) throws SQLException {
        Connection conn = null;
        try {
            conn = dbConnection.getConnectionForTransaction();

            // Validate restaurant exists and is open
            Restaurant restaurant = restaurantDAO.getRestaurantById(order.getRestaurantId());
            if (restaurant == null) {
                throw new IllegalArgumentException("Restaurant not found");
            }
            if (!restaurant.isOpen()) {
                throw new IllegalArgumentException("Restaurant is currently closed");
            }

            // Validate all menu items exist, are available, and belong to this restaurant
            List<OrderItem> orderItems = new ArrayList<>();
            double totalAmount = 0.0;

            if (itemIds.size() != quantities.size()) {
                throw new IllegalArgumentException("Item IDs and quantities must have same length");
            }

            for (int i = 0; i < itemIds.size(); i++) {
                int itemId = itemIds.get(i);
                int quantity = quantities.get(i);

                MenuItem item = menuItemDAO.getMenuItemById(itemId);
                if (item == null) {
                    throw new IllegalArgumentException("Menu item not found: " + itemId);
                }
                if (item.getRestaurantId() != order.getRestaurantId()) {
                    throw new IllegalArgumentException("Menu item " + item.getName() + " does not belong to this restaurant");
                }
                if (!item.isAvailable()) {
                    throw new IllegalArgumentException("Menu item " + item.getName() + " is not available");
                }

                OrderItem orderItem = new OrderItem();
                orderItem.setItemId(itemId);
                orderItem.setQuantity(quantity);
                orderItems.add(orderItem);

                totalAmount += item.getPrice() * quantity;
            }

            order.setTotalAmount(totalAmount);
            order.setOrderStatus("Preparing");
            order.setPaymentStatus("Pending");

            // Insert order and items in single transaction
            int orderId = orderDAO.placeOrder(conn, order, orderItems);

            // Commit transaction
            dbConnection.commit(conn);

            // Return confirmation with estimated delivery time
            OrderConfirmation confirmation = new OrderConfirmation();
            confirmation.setOrderId(orderId);
            confirmation.setMessage("Order placed successfully");
            // Mock: 30 minutes estimated delivery
            confirmation.setEstimatedDeliveryTime("30 minutes");

            return confirmation;

        } catch (SQLException e) {
            if (conn != null) {
                dbConnection.rollback(conn);
            }
            throw e;
        } catch (RuntimeException e) {
            if (conn != null) {
                dbConnection.rollback(conn);
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // reset for next use
                } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Track order status.
     */
    public OrderStatusResponse trackOrder(int orderId) throws SQLException {
        Order order = orderDAO.getOrderWithDetails(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }

        OrderStatusResponse response = new OrderStatusResponse();
        response.setOrderId(orderId);
        response.setStatus(order.getOrderStatus());
        response.setRestaurantName(order.getRestaurantName());

        // Mock: calculate remaining time
        if ("Preparing".equals(order.getOrderStatus()) || "Ready".equals(order.getOrderStatus())) {
            response.setEstimatedTime("15-20 minutes");
        } else if ("Out for Delivery".equals(order.getOrderStatus())) {
            response.setEstimatedTime("5-10 minutes");
        } else if ("Delivered".equals(order.getOrderStatus())) {
            response.setEstimatedTime("0 minutes (delivered)");
        } else {
            response.setEstimatedTime("Unknown");
        }

        return response;
    }

    /**
     * Get user's order history.
     */
    public List<Order> getOrderHistory(int userId) throws SQLException {
        return orderDAO.getOrdersByUser(userId);
    }

    /**
     * Update order status (restaurant operation).
     */
    public boolean updateOrderStatus(int orderId, String newStatus) throws SQLException {
        // Validate order exists
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }

        // Valid status transitions could be validated here
        return orderDAO.updateOrderStatus(orderId, newStatus);
    }

    /**
     * Get order details with items.
     */
    public Order getOrderDetails(int orderId) throws SQLException {
        return orderDAO.getOrderWithDetails(orderId);
    }

    /**
     * Get orders for a restaurant.
     */
    public List<Order> getRestaurantOrders(int restaurantId) throws SQLException {
        return orderDAO.getOrdersByRestaurant(restaurantId);
    }

    /**
     * Get pending orders (paid but not delivered) for admin approval.
     */
    public List<Order> getPendingOrders() throws SQLException {
        List<Order> pendingOrders = orderDAO.getPendingOrders();

        // Enrich with user and restaurant info
        for (Order order : pendingOrders) {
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
        }

        return pendingOrders;
    }

    /**
     * Approve an order for delivery (mark as delivered).
     */
    public boolean approveOrder(int orderId) throws SQLException {
        // Validate order exists
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }

        // Only allow approval if payment is completed
        if (!"Completed".equals(order.getPaymentStatus())) {
            throw new IllegalArgumentException("Payment not completed for this order");
        }

        return orderDAO.updateOrderStatus(orderId, "Delivered");
    }
}
