
package com.delivery.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void testValidUserCreation() {

        User user = new User(
                1,
                "customer",
                Role.CUSTOMER
        );

        assertEquals(1, user.getId());
        assertEquals("customer", user.getUsername());
        assertEquals(Role.CUSTOMER, user.getRole());
    }

    @Test
    void testManagerUserCreation() {

        User user = new User(
                2,
                "manager",
                Role.MANAGER
        );

        assertEquals(2, user.getId());
        assertEquals("manager", user.getUsername());
        assertEquals(Role.MANAGER, user.getRole());
    }

    @Test
    void testZeroIdIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        0,
                        "customer",
                        Role.CUSTOMER
                )
        );
    }

    @Test
    void testNegativeIdIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        -5,
                        "customer",
                        Role.CUSTOMER
                )
        );
    }

    @Test
    void testNullUsernameIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        1,
                        null,
                        Role.CUSTOMER
                )
        );
    }

    @Test
    void testEmptyUsernameIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        1,
                        "",
                        Role.CUSTOMER
                )
        );
    }

    @Test
    void testWhitespaceUsernameIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        1,
                        "    ",
                        Role.CUSTOMER
                )
        );
    }

    @Test
    void testNullRoleIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        1,
                        "customer",
                        null
                )
        );
    }

    @Test
    void testEqualsSameObject() {

        User user = new User(
                1,
                "customer",
                Role.CUSTOMER
        );

        assertEquals(user, user);
    }

    @Test
    void testEqualsUsersWithSameId() {

        User user1 = new User(
                1,
                "customer",
                Role.CUSTOMER
        );

        User user2 = new User(
                1,
                "anotherName",
                Role.MANAGER
        );

        assertEquals(user1, user2);
        assertEquals(user2, user1);
    }

    @Test
    void testEqualsUsersWithDifferentIds() {

        User user1 = new User(
                1,
                "customer",
                Role.CUSTOMER
        );

        User user2 = new User(
                2,
                "customer",
                Role.CUSTOMER
        );

        assertNotEquals(user1, user2);
    }

    @Test
    void testEqualsNullReturnsFalse() {

        User user = new User(
                1,
                "customer",
                Role.CUSTOMER
        );

        assertNotEquals(null, user);
    }

    @Test
    void testEqualsDifferentClassReturnsFalse() {

        User user = new User(
                1,
                "customer",
                Role.CUSTOMER
        );

        assertNotEquals(user, "customer");
    }

    @Test
    void testHashCodeSameId() {

        User user1 = new User(
                1,
                "customer",
                Role.CUSTOMER
        );

        User user2 = new User(
                1,
                "manager",
                Role.MANAGER
        );

        assertEquals(
                user1.hashCode(),
                user2.hashCode()
        );
    }

    @Test
    void testHashSetDoesNotDuplicateSameUserId() {

        User user1 = new User(
                1,
                "customer",
                Role.CUSTOMER
        );

        User user2 = new User(
                1,
                "anotherCustomer",
                Role.CUSTOMER
        );

        Set<User> users = new HashSet<>();

        users.add(user1);
        users.add(user2);

        assertEquals(1, users.size());
    }

    @Test
    void testToStringContainsUserInformation() {

        User user = new User(
                5,
                "customer",
                Role.CUSTOMER
        );

        String result = user.toString();

        assertTrue(result.contains("id=5"));
        assertTrue(result.contains("username='customer'"));
        assertTrue(result.contains("role=CUSTOMER"));
    }

    @Test
    void testToStringDoesNotContainPassword() {

        User user = new User(
                1,
                "customer",
                Role.CUSTOMER
        );

        String result = user.toString();

        assertFalse(
                result.toLowerCase().contains("password")
        );
    }
}
