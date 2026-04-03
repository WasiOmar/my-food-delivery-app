package com.example.fooddelivery.endpoint;

import com.example.fooddelivery.model.Payment;
import com.example.fooddelivery.service.PaymentService;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import java.sql.SQLException;

/**
 * SOAP endpoint for payment-related operations.
 */
@WebService(
    name = "PaymentService",
    targetNamespace = "http://fooddelivery.example.com/",
    serviceName = "PaymentService"
)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public class PaymentEndpoint {

    private final PaymentService paymentService;

    public PaymentEndpoint() {
        this.paymentService = new PaymentService();
    }

    /**
     * Process payment for an order.
     * Mock implementation: just marks order as paid.
     */
    @WebMethod(operationName = "processPayment")
    public boolean processPayment(
        @WebParam(name = "orderId") int orderId,
        @WebParam(name = "paymentMethod") String paymentMethod
    ) throws SQLException {
        return paymentService.processPayment(orderId, paymentMethod);
    }

    /**
     * Get payment status for an order.
     */
    @WebMethod(operationName = "getPaymentStatus")
    public String getPaymentStatus(
        @WebParam(name = "orderId") int orderId
    ) throws SQLException {
        return paymentService.getPaymentStatus(orderId);
    }

    /**
     * Get full payment details for an order.
     */
    @WebMethod(operationName = "getPaymentDetails")
    public Payment getPaymentDetails(
        @WebParam(name = "orderId") int orderId
    ) throws SQLException {
        return paymentService.getPaymentByOrder(orderId);
    }
}
