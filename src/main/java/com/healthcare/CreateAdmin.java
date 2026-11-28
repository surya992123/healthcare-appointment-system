package com.healthcare;

import com.healthcare.service.AuthService;

public class CreateAdmin {

    public static void main(String[] args) {

        try {
            AuthService authService = new AuthService();

            authService.register(
                    "admin1",
                    "Admin@123",
                    "ADMIN",
                    null
            );

            System.out.println("Admin account created successfully!");

        } catch (Exception e) {
            System.out.println("Error creating admin: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
