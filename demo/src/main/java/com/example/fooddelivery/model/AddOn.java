package com.example.fooddelivery.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Represents an add-on option for a menu item.
 */
@XmlRootElement(name = "AddOn")
@XmlAccessorType(XmlAccessType.FIELD)
public class AddOn {
    @XmlElement(name = "name")
    private String name;

    @XmlElement(name = "price")
    private double price;

    @XmlElement(name = "description")
    private String description;

    // Required for JAXB
    public AddOn() {
    }

    public AddOn(String name, double price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
