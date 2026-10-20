
package com.delivery.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.delivery.domain.Role;
import com.delivery.domain.User;

public class UserRepository {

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
}
