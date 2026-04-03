package com.example.fooddelivery.dao;

import com.example.fooddelivery.model.Payment;
import java.sql.*;

/**
 * Data Access Object for Payment entity.
 */
public class PaymentDAO extends BaseDAO<Payment> {

    @Override
    protected Payment mapRow(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setOrderId(rs.getInt("order_id"));
        payment.setAmount(rs.getDouble("amount"));
        payment.setPaymentStatus(rs.getString("payment_status"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setPaymentDate(rs.getString("payment_date"));
        return payment;
    }

    /**
     * Get payment by order ID.
     */
    public Payment getPaymentByOrder(int orderId) throws SQLException {
        String sql = "SELECT * FROM payments WHERE order_id = ?";
        return findById(sql, orderId);
    }

    /**
     * Create a new payment record.
     */
    public int createPayment(Payment payment) throws SQLException {
        String sql = """
            INSERT INTO payments (order_id, amount, payment_status, payment_method)
            VALUES (?, ?, ?, ?)
        """;
        return insert(sql,
            payment.getOrderId(),
            payment.getAmount(),
            payment.getPaymentStatus(),
            payment.getPaymentMethod()
        );
    }

    /**
     * Update payment status.
     */
    public boolean updatePaymentStatus(int paymentId, String status) throws SQLException {
        String sql = "UPDATE payments SET payment_status = ? WHERE payment_id = ?";
        int rows = update(sql, status, paymentId);
        return rows > 0;
    }

    /**
     * Update payment status by order ID.
     */
    public boolean updatePaymentStatusByOrder(int orderId, String status) throws SQLException {
        String sql = "UPDATE payments SET payment_status = ? WHERE order_id = ?";
        int rows = update(sql, status, orderId);
        return rows > 0;
    }
}
