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


/**
 * The unique identifier of the user.
 */
private final int id;

/**
 * The username used to log into the system.
 */
private final String username;

/**
 * The user's password.
 */
private final String password;

/**
 * The role assigned to the user.
 */
private final Role role;


/**
 * Creates a new user with the specified information.
 *
 * @param id the unique identifier of the user
 * @param username the user's login username
 * @param password the user's password
 * @param role the role assigned to the user
 * @throws IllegalArgumentException if the ID is not positive,
 *         the username or password is null or blank,
 *         or the role is null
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
 * Returns the unique identifier of the user.
 *
 * @return the user's ID
 */

    
    public int getId() {
        return id;
    }


/**
 * Returns the username of the user.
 *
 * @return the user's username
 */

    public String getUsername() {
        return username;
    }


/**
 * Returns the password of the user.
 *
 * @return the user's password
 */

    public String getPassword() {
        return password;
    }


/**
 * Returns the role assigned to the user.
 *
 * @return the user's role
 */

    public Role getRole() {
        return role;
    }


/**
 * Compares this user with another object based on the user ID.
 *
 * @param o the object to compare with this user
 * @return true if both objects are users with the same ID,
 *         false otherwise
 */

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id;
    }


/**
 * Generates a hash code based on the user's ID.
 *
 * @return the hash code of the user
 */

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }


/**
 * Returns a string representation of the user.
 * Includes the user ID, username, and role,
 * without displaying the password.
 *
 * @return a string containing the user's information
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