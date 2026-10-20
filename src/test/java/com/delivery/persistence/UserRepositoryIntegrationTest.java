
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Role;
import com.delivery.domain.User;

class UserRepositoryIntegrationTest {

    private final UserRepository userRepository = new UserRepository();

    @Test
    void testValidCustomerLogin() throws SQLException {
        User user = userRepository.authenticate("customer", "1234");

        assertNotNull(user);
        assertEquals("customer", user.getUsername());
        assertEquals(Role.CUSTOMER, user.getRole());
    }

    @Test
    void testValidManagerLogin() throws SQLException {
        User user = userRepository.authenticate("manager", "1234");

        assertNotNull(user);
        assertEquals("manager", user.getUsername());
        assertEquals(Role.MANAGER, user.getRole());
    }

    @Test
    void testInvalidPassword() throws SQLException {
        User user = userRepository.authenticate("customer", "wrong");

        assertNull(user);
    }

    @Test
    void testNonExistingUser() throws SQLException {
        User user = userRepository.authenticate("unknown", "1234");

        assertNull(user);
    }

    @Test
    void testNullUsername() throws SQLException {
        User user = userRepository.authenticate(null, "1234");

        assertNull(user);
    }
}
