package com.healthcare.dao;

import com.healthcare.model.*;
import com.healthcare.util.DBConnection;

import java.sql.*;
import java.util.*;
import com.healthcare.util.ValidationUtil;
import com.healthcare.exception.InvalidInputException;

public class PatientDAO {
    // STEP 3: ADD PATIENT

    public int add(Patient p)
            throws SQLException, InvalidInputException {

        // STEP 1: Validate patient information
        ValidationUtil.validateName(p.getName());
        ValidationUtil.validatePhone(p.getPhone());
        ValidationUtil.validateEmail(p.getEmail());
        ValidationUtil.validateAge(p.getAge());

        // STEP 2: Prepare SQL query
        String sql = "INSERT INTO patient " +
                "(name, age, gender, phone, email, priority_type) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        // STEP 3: Connect to database and execute query
        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getName());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getGender());
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getEmail());
            ps.setString(6, p.getPriorityType().name());

            ps.executeUpdate();

            // STEP 4: Return generated patient ID
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }


    // STEP 4: FIND ALL PATIENTS

    public List<Patient> findAll() throws SQLException {

        List<Patient> list = new ArrayList<>();

        String sql = "SELECT * FROM patient ORDER BY name";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                list.add(map(rs));

            }
        }

        return list;
    }

    // STEP 5: FIND PATIENT BY ID

    public Optional<Patient> findById(int id)
            throws SQLException {

        String sql = "SELECT * FROM patient WHERE id = ?";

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




    // STEP 6: MAP DATABASE RECORD TO PATIENT OBJECT

    private Patient map(ResultSet rs) throws SQLException {

        int id = rs.getInt("id");
        String name = rs.getString("name");
        int age = rs.getInt("age");

        String gender = rs.getString("gender");
        String phone = rs.getString("phone");
        String email = rs.getString("email");

        PriorityType type =
                PriorityType.valueOf(rs.getString("priority_type"));

        switch (type) {

            case SENIOR:
                return new SeniorPatient(
                        id, name, age, gender, phone, email);

            case EMERGENCY:
                return new EmergencyPatient(
                        id, name, age, gender, phone, email);

            default:
                return new Patient(
                        id, name, age, gender, phone, email);
        }
    }





}

