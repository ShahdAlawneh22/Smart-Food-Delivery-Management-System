
package com.delivery.service;

import java.sql.SQLException;

import com.delivery.domain.User;
import com.delivery.persistence.UserRepository;

public class LoginService {

    private final UserRepository userRepository;

    public LoginService() {
        this(new UserRepository());
    }

    public LoginService(UserRepository userRepository) {
        this.userRepository = java.util.Objects.requireNonNull(userRepository);
    }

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

