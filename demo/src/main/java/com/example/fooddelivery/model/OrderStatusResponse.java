package com.example.fooddelivery.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Response wrapper for order tracking status.
 */
@XmlRootElement(name = "OrderStatusResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class OrderStatusResponse {
    @XmlElement(name = "orderId")
    private int orderId;

    @XmlElement(name = "status")
    private String status;

    @XmlElement(name = "restaurantName")
    private String restaurantName;

    @XmlElement(name = "estimatedTime")
    private String estimatedTime;

    public OrderStatusResponse() {
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(String estimatedTime) {
        this.estimatedTime = estimatedTime;
    }
}
