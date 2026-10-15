
package com.delivery.service;

import com.delivery.domain.Role;
import com.delivery.domain.User;

public class LoginService {

    public User login(String username, String password) {

        if (username == null || password == null) {
            return null;
        }

        if (username.equals("customer") && password.equals("1234")) {
            return new User(1, "customer", "1234", Role.CUSTOMER);
        }

        if (username.equals("manager") && password.equals("1234")) {
            return new User(2, "manager", "1234", Role.MANAGER);
        }

        return null;
    }
}
