
package com.healthcare;

import com.healthcare.dao.PatientDAO;
import com.healthcare.model.Patient;
import com.healthcare.util.DBConnection;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class PatientDAOTest {

    @Test
    void testAddAndFindPatient() throws Exception {

        PatientDAO patientDAO = new PatientDAO();

        // Generate unique test data
        String phone = "9" + String.format(
                "%09d",
                System.nanoTime() % 1_000_000_000L
        );

        String email = "integration"
                + System.nanoTime()
                + "@example.com";

        // Create a patient
        Patient patient = new Patient(
                0,
                "Integration Test Patient",
                28,
                "Male",
                phone,
                email
        );

        int patientId = -1;

        try {

            // STEP 1: Insert patient
            patientId = patientDAO.add(patient);

            assertTrue(patientId > 0,
                    "Generated patient ID should be positive");

            System.out.println(
                    "Patient inserted. ID: " + patientId
            );

            // STEP 2: Find patient by ID
            Optional<Patient> result =
                    patientDAO.findById(patientId);

            assertTrue(result.isPresent(),
                    "Patient should be found by ID");

            Patient savedPatient = result.get();

            assertEquals(
                    "Integration Test Patient",
                    savedPatient.getName()
            );

            assertEquals(28, savedPatient.getAge());

            assertEquals(phone, savedPatient.getPhone());

            assertEquals(email, savedPatient.getEmail());

            System.out.println(
                    "Patient retrieved successfully!"
            );

            // STEP 3: Find all patients
            int finalPatientId = patientId;
            assertTrue(
                    patientDAO.findAll()
                            .stream()
                            .anyMatch(p -> p.getId() == finalPatientId),
                    "Inserted patient should appear in findAll()"
            );

            System.out.println(
                    "Patient found in findAll()!"
            );

        } finally {

            // STEP 4: Clean up test data
            if (patientId > 0) {

                String sql =
                        "DELETE FROM patient WHERE id = ?";

                try (Connection connection =
                             DBConnection.getInstance().getConnection();
                     PreparedStatement ps =
                             connection.prepareStatement(sql)) {

                    ps.setInt(1, patientId);
                    ps.executeUpdate();
                }
            }
        }
    }
}

