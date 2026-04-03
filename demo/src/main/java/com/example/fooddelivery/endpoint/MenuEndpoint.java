package com.example.fooddelivery.endpoint;

import com.example.fooddelivery.model.MenuItem;
import com.example.fooddelivery.service.MenuService;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import java.sql.SQLException;
import java.util.List;

/**
 * SOAP endpoint for menu-related operations.
 */
@WebService(
    name = "MenuService",
    targetNamespace = "http://fooddelivery.example.com/",
    serviceName = "MenuService"
)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public class MenuEndpoint {

    private final MenuService menuService;

    public MenuEndpoint() {
        this.menuService = new MenuService();
    }

    /**
     * Get the complete menu for a restaurant.
     */
    @WebMethod(operationName = "getRestaurantMenu")
    public List<MenuItem> getRestaurantMenu(
        @WebParam(name = "restaurantId") int restaurantId
    ) throws SQLException {
        return menuService.getRestaurantMenu(restaurantId);
    }

    /**
     * Add or update a menu item.
     * If menuItem.itemId > 0, it's an update; otherwise, it's a creation.
     */
    @WebMethod(operationName = "manageMenu")
    public boolean manageMenu(
        @WebParam(name = "menuItem") MenuItem menuItem
    ) throws SQLException {
        return menuService.manageMenuItem(menuItem);
    }

    /**
     * Toggle menu item availability.
     */
    @WebMethod(operationName = "toggleItemAvailability")
    public boolean toggleItemAvailability(
        @WebParam(name = "itemId") int itemId
    ) throws SQLException {
        return menuService.toggleItemAvailability(itemId);
    }

    /**
     * Delete a menu item.
     */
    @WebMethod(operationName = "deleteMenuItem")
    public boolean deleteMenuItem(
        @WebParam(name = "itemId") int itemId
    ) throws SQLException {
        return menuService.deleteMenuItem(itemId);
    }
}
