package com.example.fooddelivery.endpoint;

import com.example.fooddelivery.model.Order;
import com.example.fooddelivery.service.OrderService;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import java.sql.SQLException;
import java.util.List;

/**
 * SOAP endpoint for admin operations.
 * These operations are intended for administrative users.
 */
@WebService(
    name = "AdminService",
    targetNamespace = "http://fooddelivery.example.com/",
    serviceName = "AdminService"
)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public class AdminEndpoint {

    private final OrderService orderService;

    public AdminEndpoint() {
        this.orderService = new OrderService();
    }

    /**
     * Get all pending orders (paid but not delivered).
     * Returns list of orders with full details (including user and restaurant info).
     */
    @WebMethod(operationName = "getPendingOrders")
    public List<Order> getPendingOrders() throws SQLException {
        return orderService.getPendingOrders();
    }

    /**
     * Approve an order for delivery (mark as delivered).
     */
    @WebMethod(operationName = "approveOrder")
    public boolean approveOrder(
        @WebParam(name = "orderId") int orderId
    ) throws SQLException {
        return orderService.approveOrder(orderId);
    }
}
