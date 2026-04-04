package com.example.fooddelivery.service;

import com.example.fooddelivery.dao.OrderDAO;
import com.example.fooddelivery.dao.PaymentDAO;
import com.example.fooddelivery.model.Payment;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Service layer for payment-related operations.
 * Implements a mock payment system for MVP.
 */
public class PaymentService {
    private final PaymentDAO paymentDAO;
    private final OrderDAO orderDAO;

    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
        this.orderDAO = new OrderDAO();
    }

    /**
     * Process payment for an order.
     * Mock implementation: creates payment record with Completed status.
     */
    public boolean processPayment(int orderId, String paymentMethod) throws SQLException {
        // Verify order exists
        if (orderDAO.getOrderById(orderId) == null) {
            throw new IllegalArgumentException("Order not found with ID: " + orderId);
        }

        // Check if payment already exists
        Payment existing = paymentDAO.getPaymentByOrder(orderId);
        if (existing != null) {
            // Payment already exists, just update status
            paymentDAO.updatePaymentStatusByOrder(orderId, "Completed");
            // Also update order payment status
            orderDAO.updatePaymentStatus(orderId, "Completed");
            return true;
        }

        // Create new payment
        var order = orderDAO.getOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }

        Payment payment = new Payment(orderId, order.getTotalAmount(), paymentMethod);
        payment.setPaymentStatus("Completed");

        int paymentId = paymentDAO.createPayment(payment);
        if (paymentId > 0) {
            // Update order payment status
            orderDAO.updatePaymentStatus(orderId, "Completed");
            return true;
        }
        return false;
    }

    /**
     * Get payment status for an order.
     */
    public String getPaymentStatus(int orderId) throws SQLException {
        Payment payment = paymentDAO.getPaymentByOrder(orderId);
        if (payment == null) {
            return "Pending";
        }
        return payment.getPaymentStatus();
    }

    /**
     * Get payment details for an order.
     */
    public Payment getPaymentByOrder(int orderId) throws SQLException {
        return paymentDAO.getPaymentByOrder(orderId);
    }
}
