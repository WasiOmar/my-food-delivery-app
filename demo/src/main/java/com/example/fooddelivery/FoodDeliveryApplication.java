package com.example.fooddelivery;

import com.example.fooddelivery.endpoint.AdminEndpoint;
import com.example.fooddelivery.endpoint.MenuEndpoint;
import com.example.fooddelivery.endpoint.OrderEndpoint;
import com.example.fooddelivery.endpoint.PaymentEndpoint;
import com.example.fooddelivery.endpoint.RestaurantEndpoint;
import com.example.fooddelivery.endpoint.UserEndpoint;
import com.example.fooddelivery.util.DatabaseConnection;

import jakarta.xml.ws.Endpoint;

/**
 * Main application class to start the SOAP web services.
 */
public class FoodDeliveryApplication {

    public static void main(String[] args) {
        try {
            // Initialize database
            DatabaseConnection db = DatabaseConnection.getInstance();
            db.addShutdownHook();

            System.out.println("Starting Food Delivery SOAP Services...");

            // Publish Restaurant Service
            Endpoint restaurantEndpoint = Endpoint.create(new RestaurantEndpoint());
            String restaurantUrl = "http://localhost:8081/restaurant";
            restaurantEndpoint.publish(restaurantUrl);
            System.out.println("Restaurant Service published at: " + restaurantUrl + "?wsdl");

            // Publish User Service
            Endpoint userEndpoint = Endpoint.create(new UserEndpoint());
            String userUrl = "http://localhost:8081/user";
            userEndpoint.publish(userUrl);
            System.out.println("User Service published at: " + userUrl + "?wsdl");

            // Publish Menu Service
            Endpoint menuEndpoint = Endpoint.create(new MenuEndpoint());
            String menuUrl = "http://localhost:8081/menu";
            menuEndpoint.publish(menuUrl);
            System.out.println("Menu Service published at: " + menuUrl + "?wsdl");

            // Publish Order Service
            Endpoint orderEndpoint = Endpoint.create(new OrderEndpoint());
            String orderUrl = "http://localhost:8081/order";
            orderEndpoint.publish(orderUrl);
            System.out.println("Order Service published at: " + orderUrl + "?wsdl");

            // Publish Payment Service
            Endpoint paymentEndpoint = Endpoint.create(new PaymentEndpoint());
            String paymentUrl = "http://localhost:8081/payment";
            paymentEndpoint.publish(paymentUrl);
            System.out.println("Payment Service published at: " + paymentUrl + "?wsdl");

            // Publish Admin Service
            Endpoint adminEndpoint = Endpoint.create(new AdminEndpoint());
            String adminUrl = "http://localhost:8081/admin";
            adminEndpoint.publish(adminUrl);
            System.out.println("Admin Service published at: " + adminUrl + "?wsdl");

            System.out.println("\nAll services are running. Press Ctrl+C to stop.\n");

            // Keep the application running
            Thread.sleep(Long.MAX_VALUE);

        } catch (Exception e) {
            System.err.println("Error starting server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
