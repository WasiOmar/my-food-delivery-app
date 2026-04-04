package com.example.fooddelivery.endpoint;

import java.sql.SQLException;

import com.example.fooddelivery.model.User;
import com.example.fooddelivery.service.UserService;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

/**
 * SOAP endpoint for user-related operations.
 */
@WebService(
    name = "UserService",
    targetNamespace = "http://fooddelivery.example.com/",
    serviceName = "UserService"
)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public class UserEndpoint {

    private final UserService userService;

    public UserEndpoint() {
        this.userService = new UserService();
    }

    /**
     * Register a new user.
     */
    @WebMethod(operationName = "registerUser")
    public int registerUser(
        @WebParam(name = "user") User user
    ) throws SQLException {
        return userService.registerUser(user);
    }

    /**
     * Authenticate user with email and password.
     * Returns user object if successful, null otherwise.
     */
    @WebMethod(operationName = "authenticateUser")
    public User authenticateUser(
        @WebParam(name = "email") String email,
        @WebParam(name = "password") String password
    ) throws SQLException {
        return userService.authenticateUser(email, password);
    }

    /**
     * Get user profile with order history.
     */
    @WebMethod(operationName = "getUserProfile")
    public User getUserProfile(
        @WebParam(name = "userId") int userId
    ) throws SQLException {
        return userService.getUserProfile(userId);
    }

    /**
     * Get user by ID.
     */
    @WebMethod(operationName = "getUserById")
    public User getUserById(
        @WebParam(name = "userId") int userId
    ) throws SQLException {
        return userService.getUserById(userId);
    }
}
