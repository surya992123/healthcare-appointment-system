package com.healthcare.dao;

import com.healthcare.model.*;
import com.healthcare.util.DBConnection;

import java.sql.*;
import java.util.*;
import com.healthcare.util.ValidationUtil;
import com.healthcare.exception.InvalidInputException;

public class        DoctorDAO {

    // STEP 1: ADD DOCTOR


    public int add(Doctor d)
            throws SQLException, InvalidInputException {

        // Step 1: Validate doctor information
        ValidationUtil.validateName(d.getName());
        ValidationUtil.validatePhone(d.getPhone());
        ValidationUtil.validateEmail(d.getEmail());

        // Step 2: SQL query
        String sql = "INSERT INTO doctor " +
                "(name, specialty, phone, email, experience_years, consultation_fee) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        // Step 3: Database connection
        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, d.getName());
            ps.setString(2, d.getSpecialty().name());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getEmail());
            ps.setInt(5, d.getExperienceYears());
            ps.setDouble(6, d.getFee());

            ps.executeUpdate();

            // Step 4: Return generated ID
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public List<Doctor> findAll() throws SQLException {

        List<Doctor> list = new ArrayList<>();

        String sql = "SELECT * FROM doctor ORDER BY name";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }
        }

        return list;
    }

    // STEP 3: FIND DOCTOR BY ID

    public Optional<Doctor> findById(int id)
            throws SQLException {

        String sql = "SELECT * FROM doctor WHERE id = ?";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(map(rs));
                }

                return Optional.empty();
            }
        }
    }

    // STEP 4: SEARCH DOCTOR BY NAME

    public List<Doctor> searchDoctor(String name)
            throws SQLException {

        List<Doctor> list = new ArrayList<>();

        String sql = "SELECT * FROM doctor WHERE name LIKE ?";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }

        return list;
    }

    // STEP 5: SEARCH DOCTOR BY SPECIALTY

    public List<Doctor> searchDoctor(Specialty s)
            throws SQLException {

        List<Doctor> list = new ArrayList<>();

        String sql = "SELECT * FROM doctor WHERE specialty = ?";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, s.name());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }

        return list;
    }

    // STEP 6: MAP DATABASE RECORD TO DOCTOR OBJECT

    private Doctor map(ResultSet rs) throws SQLException {

        return new Doctor(
                rs.getInt("id"),
                rs.getString("name"),
                Specialty.valueOf(rs.getString("specialty")),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getInt("experience_years"),
                rs.getDouble("consultation_fee")
        );
    }








}