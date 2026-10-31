
package com.delivery.service;

import java.sql.SQLException;

import com.delivery.domain.User;
import com.delivery.persistence.UserRepository;

/**
 * Provides the login service component of the Smart Food Delivery Management System.
 */
public class LoginService {

    private final UserRepository userRepository;

    /**
     * Creates a login service instance.
     */
    public LoginService() {
        this(new UserRepository());
    }

    /**
     * Creates a login service instance.
     *
     * @param userRepository the user repository value
     */
    public LoginService(UserRepository userRepository) {
        this.userRepository = java.util.Objects.requireNonNull(userRepository);
    }

    /**
     * Performs the login operation.
     *
     * @param username the username value
     * @param password the password value
     * @return the result of this operation
     */
    public User login(String username, String password) {

        if (username == null || password == null ||
                username.isBlank() || password.isBlank()) {
            return null;
        }

        try {
            return userRepository.authenticate(username, password);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to connect to the database.", e);
        }
    }
}

