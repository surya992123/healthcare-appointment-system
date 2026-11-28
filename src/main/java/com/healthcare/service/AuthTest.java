
package com.healthcare.service;
import com.healthcare.service.AuthService;


import com.healthcare.service.AuthService;

public class AuthTest {

    public static void main(String[] args) throws Exception {

        AuthService auth = new AuthService();

        // Test login with an already registered user
        AuthService.AuthResult result =
                auth.login("testuser", "test123");

        if (result != null) {
            System.out.println("Login successful!");
            System.out.println("Role: " + result.getRole());
            System.out.println("Ref ID: " + result.getRefId());
        } else {
            System.out.println("Login failed!");
        }

        // Test incorrect password
        AuthService.AuthResult wrong =
                auth.login("testuser", "wrong123");

        System.out.println(
                wrong == null
                        ? "Incorrect password rejected!"
                        : "Unexpected login success!"
        );
    }
}
