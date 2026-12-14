
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Role;
import com.delivery.domain.User;

class UserRepositoryIntegrationTest {

    private final UserRepository userRepository =
            new UserRepository();

    @Test
    void testValidCustomerLogin() throws SQLException {

        User user = userRepository.authenticate(
                "customer", "Customer@2026"
        );

        assertNotNull(user);
        assertEquals("customer", user.getUsername());
        assertEquals(Role.CUSTOMER, user.getRole());
    }

    @Test
    void testValidManagerLogin() throws SQLException {

        User user = userRepository.authenticate(
                "manager", "Manager@2026"
        );

        assertNotNull(user);
        assertEquals("manager", user.getUsername());
        assertEquals(Role.MANAGER, user.getRole());
    }

    @Test
    void testInvalidPassword() throws SQLException {

        User user = userRepository.authenticate(
                "customer", "wrong"
        );

        assertNull(user);
    }

    @Test
    void testNonExistingUser() throws SQLException {

        User user = userRepository.authenticate(
                "unknown", "1234"
        );

        assertNull(user);
    }

    @Test
    void testNullUsername() throws SQLException {

        User user = userRepository.authenticate(
                null, "1234"
        );

        assertNull(user);
    }

    @Test
    void testFindEmailByUserId() throws SQLException {

        UserRepository repository =
                new UserRepository();

        // Customer 1 has an email registered.
        String email = repository.findEmailByUserId(1);

        assertNotNull(email);
        assertFalse(email.isBlank());
        assertTrue(email.contains("@"));

        // Customer 2 has no email registered.
        assertNull(repository.findEmailByUserId(3));

        // Manager is not a customer.
        assertNull(repository.findEmailByUserId(2));

        // Invalid user ID.
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.findEmailByUserId(0)
        );
    }
}
