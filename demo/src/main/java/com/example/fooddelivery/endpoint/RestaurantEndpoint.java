package com.example.fooddelivery.endpoint;

import com.example.fooddelivery.model.Restaurant;
import com.example.fooddelivery.service.RestaurantService;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import java.sql.SQLException;
import java.util.List;

/**
 * SOAP endpoint for restaurant-related operations.
 */
@WebService(
    name = "RestaurantService",
    targetNamespace = "http://fooddelivery.example.com/",
    serviceName = "RestaurantService"
)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public class RestaurantEndpoint {

    private final RestaurantService restaurantService;

    public RestaurantEndpoint() {
        this.restaurantService = new RestaurantService();
    }

    /**
     * Get nearby restaurants based on delivery address.
     */
    @WebMethod(operationName = "getRestaurants")
    public List<Restaurant> getRestaurants(
        @WebParam(name = "deliveryAddress") String deliveryAddress
    ) throws SQLException {
        return restaurantService.getNearbyRestaurants(deliveryAddress);
    }

    /**
     * Register a new restaurant.
     */
    @WebMethod(operationName = "registerRestaurant")
    public boolean registerRestaurant(
        @WebParam(name = "restaurant") Restaurant restaurant
    ) throws SQLException {
        return restaurantService.registerRestaurant(restaurant);
    }

    /**
     * Get restaurant details by ID.
     */
    @WebMethod(operationName = "getRestaurantDetails")
    public Restaurant getRestaurantDetails(
        @WebParam(name = "restaurantId") int restaurantId
    ) throws SQLException {
        return restaurantService.getRestaurantDetails(restaurantId);
    }

    /**
     * Update restaurant information.
     */
    @WebMethod(operationName = "updateRestaurant")
    public boolean updateRestaurant(
        @WebParam(name = "restaurant") Restaurant restaurant
    ) throws SQLException {
        return restaurantService.updateRestaurant(restaurant);
    }

    /**
     * Set restaurant open/closed status.
     */
    @WebMethod(operationName = "setRestaurantAvailability")
    public boolean setRestaurantAvailability(
        @WebParam(name = "restaurantId") int restaurantId,
        @WebParam(name = "isOpen") boolean isOpen
    ) throws SQLException {
        return restaurantService.setRestaurantAvailability(restaurantId, isOpen);
    }
}
