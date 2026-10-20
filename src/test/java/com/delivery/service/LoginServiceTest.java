
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Role;
import com.delivery.domain.User;
import com.delivery.persistence.UserRepository;

class LoginServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final LoginService loginService = new LoginService(userRepository);

    @Test
    void testValidCustomerLogin() throws SQLException {
        User expected = new User(1, "customer", Role.CUSTOMER);

        when(userRepository.authenticate("customer", "1234"))
                .thenReturn(expected);

        User actual = loginService.login("customer", "1234");

        assertNotNull(actual);
        assertEquals("customer", actual.getUsername());
        assertEquals(Role.CUSTOMER, actual.getRole());
    }

    @Test
    void testValidManagerLogin() throws SQLException {
        User expected = new User(2, "manager", Role.MANAGER);

        when(userRepository.authenticate("manager", "1234"))
                .thenReturn(expected);

        User actual = loginService.login("manager", "1234");

        assertNotNull(actual);
        assertEquals("manager", actual.getUsername());
        assertEquals(Role.MANAGER, actual.getRole());
    }

    @Test
    void testInvalidLogin() throws SQLException {
        when(userRepository.authenticate("customer", "wrong"))
                .thenReturn(null);

        User user = loginService.login("customer", "wrong");

        assertNull(user);
    }

    @Test
    void testNullUsername() throws SQLException {
        User user = loginService.login(null, "1234");

        assertNull(user);
        verifyNoInteractions(userRepository);
    }

    @Test
    void testDatabaseError() throws SQLException {
        when(userRepository.authenticate("customer", "1234"))
                .thenThrow(new SQLException("Database unavailable"));

        assertThrows(
                IllegalStateException.class,
                () -> loginService.login("customer", "1234")
        );
    }
}
