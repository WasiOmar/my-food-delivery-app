package com.example.fooddelivery.endpoint;

import java.sql.SQLException;
import java.util.List;

import com.example.fooddelivery.model.Order;
import com.example.fooddelivery.model.OrderConfirmation;
import com.example.fooddelivery.model.OrderStatusResponse;
import com.example.fooddelivery.service.OrderService;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

/**
 * SOAP endpoint for order-related operations.
 */
@WebService(
    name = "OrderService",
    targetNamespace = "http://fooddelivery.example.com/",
    serviceName = "OrderService"
)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public class OrderEndpoint {

    private final OrderService orderService;

    public OrderEndpoint() {
        this.orderService = new OrderService();
    }

    /**
     * Place an order.
     * Inputs: restaurantId, userId, deliveryAddress, list of itemIds and quantities.
     * Using a wrapper object would be better but for simplicity we pass as separate parameters.
     */
    @WebMethod(operationName = "placeOrder")
    public OrderConfirmation placeOrder(
        @WebParam(name = "restaurantId") int restaurantId,
        @WebParam(name = "userId") int userId,
        @WebParam(name = "deliveryAddress") String deliveryAddress,
        @WebParam(name = "itemIds") List<Integer> itemIds,
        @WebParam(name = "quantities") List<Integer> quantities
    ) throws SQLException {
        // Build Order object
        Order order = new Order();
        order.setUserId(userId);
        order.setRestaurantId(restaurantId);
        order.setDeliveryAddress(deliveryAddress);

        // Delegate to service (which handles transaction)
        return orderService.placeOrder(order, itemIds, quantities);
    }

    /**
     * Track order status.
     */
    @WebMethod(operationName = "trackOrder")
    public OrderStatusResponse trackOrder(
        @WebParam(name = "orderId") int orderId
    ) throws SQLException {
        return orderService.trackOrder(orderId);
    }

    /**
     * Get order history for a user.
     */
    @WebMethod(operationName = "getOrderHistory")
    public List<Order> getOrderHistory(
        @WebParam(name = "userId") int userId
    ) throws SQLException {
        return orderService.getOrderHistory(userId);
    }

    /**
     * Get full order details by ID.
     */
    @WebMethod(operationName = "getOrderDetails")
    public Order getOrderDetails(
        @WebParam(name = "orderId") int orderId
    ) throws SQLException {
        return orderService.getOrderDetails(orderId);
    }

    /**
     * Update order status (for restaurants).
     */
    @WebMethod(operationName = "manageOrderStatus")
    public boolean manageOrderStatus(
        @WebParam(name = "orderId") int orderId,
        @WebParam(name = "newStatus") String newStatus
    ) throws SQLException {
        return orderService.updateOrderStatus(orderId, newStatus);
    }

    /**
     * Get orders for a restaurant.
     */
    @WebMethod(operationName = "getRestaurantOrders")
    public List<Order> getRestaurantOrders(
        @WebParam(name = "restaurantId") int restaurantId
    ) throws SQLException {
        return orderService.getRestaurantOrders(restaurantId);
    }
}

