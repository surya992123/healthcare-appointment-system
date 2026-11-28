
package com.healthcare.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;

public class PasswordUtil {

    // Generate a random 16-byte salt
    public static String newSalt() {

        byte[] b = new byte[16];

        new SecureRandom().nextBytes(b);

        return Base64.getEncoder().encodeToString(b);
    }

    // Hash password using SHA-256
    public static String hash(String password, String salt) {

        try {

            MessageDigest md =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = md.digest(
                    (salt + password).getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashedBytes);

        } catch (NoSuchAlgorithmException e) {

            throw new RuntimeException(e);
        }
    }
}

