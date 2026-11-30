
package com.healthcare.service;
import java.sql.Statement;

import com.healthcare.util.DBConnection;
import com.healthcare.util.PasswordUtil;

import java.sql.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class AuthService {

    // Register a new user
    public void register(
            String username,
            String password,
            String role,
            Integer refId
    ) throws SQLException {

        // Basic validation
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Username and password cannot be empty."
            );
        }

        if (!role.equals("ADMIN")
                && !role.equals("DOCTOR")
                && !role.equals("PATIENT")) {
            throw new IllegalArgumentException("Invalid user role.");
        }

        // Generate salt and password hash
        String salt = PasswordUtil.newSalt();
        String passwordHash = PasswordUtil.hash(password, salt);

        String sql = "INSERT INTO healthcare_db.users "
                + "(username, password_hash, salt, role, ref_id) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con =
                     DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, passwordHash);
            ps.setString(3, salt);
            ps.setString(4, role);

            if (refId == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, refId);
            }

            ps.executeUpdate();
        }
    }

    // Login an existing user
    public AuthResult login(
            String username,
            String password
    ) throws SQLException {

        String sql = "SELECT password_hash, salt, role, ref_id "
                + "FROM healthcare_db.users WHERE username = ?";

        try (Connection con =
                     DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                // Username not found
                if (!rs.next()) {
                    return null;
                }

                String storedHash = rs.getString("password_hash");
                String storedSalt = rs.getString("salt");

                // Hash the entered password using stored salt
                String enteredHash =
                        PasswordUtil.hash(password, storedSalt);

                // Compare hashes
                boolean valid = MessageDigest.isEqual(
                        storedHash.getBytes(StandardCharsets.UTF_8),
                        enteredHash.getBytes(StandardCharsets.UTF_8)
                );

                if (!valid) {
                    return null;
                }

                // Successful login
                String role = rs.getString("role");

                int id = rs.getInt("ref_id");
                Integer refId = rs.wasNull() ? null : id;

                return new AuthResult(role, refId);
            }
        }
    }

    // Stores login result
    public static class AuthResult {

        private final String role;
        private final Integer refId;

        public AuthResult(String role, Integer refId) {
            this.role = role;
            this.refId = refId;
        }

        public String getRole() {
            return role;
        }

        public Integer getRefId() {
            return refId;
        }
    }

    public void registerPatient(
            String name,
            int age,
            String gender,
            String phone,
            String email,
            String username,
            String password
    ) throws SQLException {

        if (name == null || name.trim().length() < 2) {
            throw new IllegalArgumentException("Enter a valid name.");
        }

        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 0 and 120.");
        }

        if (phone == null || !phone.matches("[6-9]\\d{9}")) {
            throw new IllegalArgumentException("Enter a valid 10-digit phone.");
        }

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Username and password cannot be empty."
            );
        }

        if (email != null && !email.trim().isEmpty()
                && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Enter a valid email.");
        }

        String salt = PasswordUtil.newSalt();
        String hash = PasswordUtil.hash(password, salt);

        String patientSql =
                "INSERT INTO healthcare_db.patient "
                        + "(name, age, gender, phone, email, priority_type) "
                        + "VALUES (?, ?, ?, ?, ?, 'NORMAL')";

        String userSql =
                "INSERT INTO healthcare_db.users "
                        + "(username, password_hash, salt, role, ref_id) "
                        + "VALUES (?, ?, ?, 'PATIENT', ?)";

        try (Connection con =
                     DBConnection.getInstance().getConnection()) {

            con.setAutoCommit(false);

            try {
                int patientId;

                try (PreparedStatement ps = con.prepareStatement(
                        patientSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, name.trim());
                    ps.setInt(2, age);
                    ps.setString(3, gender);
                    ps.setString(4, phone);

                    if (email == null || email.trim().isEmpty()) {
                        ps.setNull(5, Types.VARCHAR);
                    } else {
                        ps.setString(5, email.trim());
                    }

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Patient ID not generated.");
                        }
                        patientId = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(userSql)) {
                    ps.setString(1, username.trim());
                    ps.setString(2, hash);
                    ps.setString(3, salt);
                    ps.setInt(4, patientId);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

}

