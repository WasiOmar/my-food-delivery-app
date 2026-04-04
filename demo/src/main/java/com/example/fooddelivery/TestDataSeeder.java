package com.example.fooddelivery;

import com.example.fooddelivery.dao.RestaurantDAO;
import com.example.fooddelivery.dao.MenuItemDAO;
import com.example.fooddelivery.dao.UserDAO;
import com.example.fooddelivery.model.Restaurant;
import com.example.fooddelivery.model.MenuItem;
import com.example.fooddelivery.model.User;
import com.example.fooddelivery.util.DatabaseConnection;

import java.sql.Connection;

/**
 * Simple seeder to populate the database with test data.
 */
public class TestDataSeeder {
    public static void main(String[] args) {
        DatabaseConnection db = null;
        Connection conn = null;
        try {
            db = DatabaseConnection.getInstance();
            conn = db.getConnection();

            // Create a regular user
            UserDAO userDAO = new UserDAO();
            User user = new User();
            user.setName("John Doe");
            user.setEmail("john@example.com");
            user.setPassword("password123");
            user.setAdmin(false);
            int userId = userDAO.createUser(user);
            System.out.println("Created user with ID: " + userId);

            // Create an admin user
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@foodapp.com");
            admin.setPassword("admin123");
            admin.setAdmin(true);
            int adminId = userDAO.createUser(admin);
            System.out.println("Created admin user with ID: " + adminId);

            // Create a restaurant
            RestaurantDAO restaurantDAO = new RestaurantDAO();
            Restaurant restaurant = new Restaurant();
            restaurant.setName("Pizza Palace");
            restaurant.setLocation("123 Main St, New York");
            restaurant.setCuisineType("Italian");
            restaurant.setPhoneNumber("555-0123");
            restaurant.setOpeningHours("9:00 AM - 11:00 PM");
            restaurant.setOpen(true);
            int restaurantId = restaurantDAO.addRestaurant(restaurant);
            System.out.println("Created restaurant with ID: " + restaurantId);

            // Create menu items
            MenuItemDAO menuItemDAO = new MenuItemDAO();
            MenuItem item1 = new MenuItem();
            item1.setRestaurantId(restaurantId);
            item1.setName("Margherita Pizza");
            item1.setDescription("Classic cheese and tomato pizza");
            item1.setPrice(12.99);
            item1.setAvailable(true);
            int itemId1 = menuItemDAO.addMenuItem(item1);
            System.out.println("Created menu item: Margherita Pizza (ID: " + itemId1 + ")");

            MenuItem item2 = new MenuItem();
            item2.setRestaurantId(restaurantId);
            item2.setName("Pepperoni Pizza");
            item2.setDescription("Pizza with pepperoni topping");
            item2.setPrice(14.99);
            item2.setAvailable(true);
            int itemId2 = menuItemDAO.addMenuItem(item2);
            System.out.println("Created menu item: Pepperoni Pizza (ID: " + itemId2 + ")");

            MenuItem item3 = new MenuItem();
            item3.setRestaurantId(restaurantId);
            item3.setName("Garlic Bread");
            item3.setDescription("Toasted bread with garlic butter");
            item3.setPrice(4.99);
            item3.setAvailable(true);
            int itemId3 = menuItemDAO.addMenuItem(item3);
            System.out.println("Created menu item: Garlic Bread (ID: " + itemId3 + ")");

            // Commit the transaction
            db.commit(conn);

            System.out.println("\nSample data inserted successfully!");
            System.out.println("You can now test the SOAP endpoints with:");
            System.out.println("- userId: " + userId);
            System.out.println("- restaurantId: " + restaurantId);
            System.out.println("- itemIds: " + itemId1 + ", " + itemId2 + ", " + itemId3);

        } catch (Exception e) {
            if (conn != null) {
                try {
                    db.rollback(conn);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.closeConnection();
            }
        }
    }
}
