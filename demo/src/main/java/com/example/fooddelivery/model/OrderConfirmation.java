package com.example.fooddelivery.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Response wrapper for order placement confirmation.
 */
@XmlRootElement(name = "OrderConfirmation")
@XmlAccessorType(XmlAccessType.FIELD)
public class OrderConfirmation {
    @XmlElement(name = "orderId")
    private int orderId;

    @XmlElement(name = "message")
    private String message;

    @XmlElement(name = "estimatedDeliveryTime")
    private String estimatedDeliveryTime;

    public OrderConfirmation() {
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getEstimatedDeliveryTime() {
        return estimatedDeliveryTime;
    }

    public void setEstimatedDeliveryTime(String estimatedDeliveryTime) {
        this.estimatedDeliveryTime = estimatedDeliveryTime;
    }
}
