
package com.delivery.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.delivery.domain.Role;
import com.delivery.domain.User;

/**
 * Provides the user repository component of the Smart Food Delivery Management System.
     
 */
public class UserRepository {

    /**
     * Creates a UserRepository instance.
    
     */
    public UserRepository() {
    }


    /**
     * Performs the authenticate operation.
     *
     * @param username the username value
     * @param password the password value
     * @return the result of this operation
     * @throws SQLException if a database operation fails
     */
    public User authenticate(String username, String password)
            throws SQLException {

        if (username == null || password == null) {
            return null;
        }

        String sql = """
                SELECT id, username, role
                FROM users
                WHERE username = ?
                  AND password_hash = crypt(?, password_hash)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return new User(
                            result.getInt("id"),
                            result.getString("username"),
                            Role.valueOf(result.getString("role"))
                    );
                }
            }
        }

        return null;
    }

    // Sprint 3 - Get a customer's email address for notifications
    /**
     * Finds email by user id.
     *
     * @param userId the user id value
     * @return the result of this operation
     * @throws SQLException if a database operation fails
     */
    public String findEmailByUserId(int userId) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "User ID must be positive");
        }

        String sql = """
                SELECT email
                FROM users
                WHERE id = ?
                  AND role = 'CUSTOMER'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String email = result.getString("email");

                    if (email != null && !email.trim().isEmpty()) {
                        return email.trim();
                    }
                }
            }
        }

        return null;
    }
}
