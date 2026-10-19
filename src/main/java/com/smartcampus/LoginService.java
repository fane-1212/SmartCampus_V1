
package com.smartcampus;

public class LoginService {

    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        if (username.isBlank() || password.isBlank()) {
            return false;
        }

        return true;
    }
}
