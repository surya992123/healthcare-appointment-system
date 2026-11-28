
package com.healthcare.util;

import com.healthcare.exception.InvalidInputException;

public class ValidationUtil {

    // Validate Indian 10-digit phone number
    public static void validatePhone(String phone)
            throws InvalidInputException {

        if (phone == null || !phone.matches("[6-9]\\d{9}")) {
            throw new InvalidInputException(
                    "Phone must be a valid 10-digit number"
            );
        }
    }

    // Validate email address
    public static void validateEmail(String email)
            throws InvalidInputException {

        if (email != null && !email.isBlank()
                && !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) {

            throw new InvalidInputException("Invalid email");
        }
    }

    // Validate name
    public static void validateName(String name)
            throws InvalidInputException {

        if (name == null || name.trim().length() < 2) {
            throw new InvalidInputException("Name is too short");
        }
    }

    // Validate age
    public static void validateAge(int age)
            throws InvalidInputException {

        if (age < 0 || age > 120) {
            throw new InvalidInputException(
                    "Age must be between 0 and 120"
            );
        }
    }
}

