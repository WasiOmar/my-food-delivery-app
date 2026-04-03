package com.example.fooddelivery.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Represents a restaurant entity.
 */
@XmlRootElement(name = "Restaurant")
@XmlAccessorType(XmlAccessType.FIELD)
public class Restaurant {
    @XmlElement(name = "restaurantId")
    private int restaurantId;

    @XmlElement(name = "name")
    private String name;

    @XmlElement(name = "location")
    private String location;

    @XmlElement(name = "cuisineType")
    private String cuisineType;

    @XmlElement(name = "phoneNumber")
    private String phoneNumber;

    @XmlElement(name = "openingHours")
    private String openingHours;

    @XmlElement(name = "isOpen")
    private boolean isOpen;

    // Required for JAXB
    public Restaurant() {
    }

    public Restaurant(String name, String location, String cuisineType, String phoneNumber, String openingHours, boolean isOpen) {
        this.name = name;
        this.location = location;
        this.cuisineType = cuisineType;
        this.phoneNumber = phoneNumber;
        this.openingHours = openingHours;
        this.isOpen = isOpen;
    }

    // Getters and setters
    public int getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(int restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCuisineType() {
        return cuisineType;
    }

    public void setCuisineType(String cuisineType) {
        this.cuisineType = cuisineType;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(String openingHours) {
        this.openingHours = openingHours;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void setOpen(boolean open) {
        isOpen = open;
    }
}
