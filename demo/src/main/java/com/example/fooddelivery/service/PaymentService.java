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

        // Get order to get amount
        // In real scenario, orderDAO would provide totalAmount
        // Use separate DAO to get order
        Payment existing = paymentDAO.getPaymentByOrder(orderId);
        if (existing != null) {
            // Payment already exists, just update status
            return paymentDAO.updatePaymentStatusByOrder(orderId, "Completed");
        }

        // Create new payment
        // For MVP, we'll hardcode amount by fetching order
        // In practice, the orderDAO would give us the amount
        // Let's fetch the order to get totalAmount
        // But our OrderDAO's getOrderById doesn't populate items.
        // We'll trust that the amount was passed correctly from the frontend.
        // Let's use a default amount or throw error.
        // Actually, we can get totalAmount from orders table directly.
        // We'll use a direct query via DAO.

        // Since orderDAO.getOrderById returns an Order with totalAmount, let's use that
        var order = orderDAO.getOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }

        Payment payment = new Payment(orderId, order.getTotalAmount(), paymentMethod);
        payment.setPaymentStatus("Completed");

        int paymentId = paymentDAO.createPayment(payment);
        return paymentId > 0;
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
