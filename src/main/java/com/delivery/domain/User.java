package com.delivery.domain;

import java.util.Objects;

/**
 * Represents a user in the food delivery system.
 * <p>
 * This class encapsulates user credentials and role information.
 * Users can be customers, managers, or drivers.
 * </p>
 * 
 * @author Shahd-Alawneh
 * @version 1.0
 */
public class User {

    private final int id;
    private final String username;
    private final String password;
    private final Role role;

    /**
     * Constructs a new User with the specified details.
     *
     * @param id       the unique identifier for the user
     * @param username the username for authentication
     * @param password the password for authentication
     * @param role     the role of the user (CUSTOMER, MANAGER, or DRIVER)
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public User(int id, String username, String password, Role role) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    /**
     * Gets the unique identifier of the user.
     *
     * @return the user ID
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the username of the user.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Gets the password of the user.
     *
     * @return the password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Gets the role of the user.
     *
     * @return the user role
     */
    public Role getRole() {
        return role;
    }

    /**
     * Checks if this user is equal to another object.
     *
     * @param o the object to compare with
     * @return true if the users have the same ID, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id;
    }

    /**
     * Generates a hash code for this user based on ID.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a string representation of the user.
     *
     * @return a string containing user details (excluding password for security)
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role=" + role +
                '}';
    }
}         