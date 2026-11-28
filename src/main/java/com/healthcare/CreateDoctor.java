
package com.healthcare;

import com.healthcare.service.AuthService;

public class CreateDoctor {

    public static void main(String[] args) {

        try {
            AuthService authService = new AuthService();

            authService.register(
                    "doctor1",
                    "Doctor@123",
                    "DOCTOR",
                    1
            );

            System.out.println("Doctor account created successfully!");

        } catch (Exception e) {
            System.out.println("Error creating doctor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

