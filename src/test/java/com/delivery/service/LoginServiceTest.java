
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Role;
import com.delivery.domain.User;

class LoginServiceTest {

    private final LoginService loginService = new LoginService();

    @Test
    void testValidCustomerLogin() {
        User user = loginService.login("customer", "1234");

        assertNotNull(user);
        assertEquals("customer", user.getUsername());
        assertEquals(Role.CUSTOMER, user.getRole());
    }

    @Test
    void testValidManagerLogin() {
        User user = loginService.login("manager", "1234");

        assertNotNull(user);
        assertEquals("manager", user.getUsername());
        assertEquals(Role.MANAGER, user.getRole());
    }

    @Test
    void testInvalidLogin() {
        User user = loginService.login("customer", "wrong");

        assertNull(user);
    }

    @Test
    void testNullUsername() {
        User user = loginService.login(null, "1234");

        assertNull(user);
    }
}
