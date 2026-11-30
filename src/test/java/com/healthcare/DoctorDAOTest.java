
package com.healthcare;

import com.healthcare.dao.DoctorDAO;
import com.healthcare.model.Doctor;
import com.healthcare.model.Specialty;
import com.healthcare.util.DBConnection;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class DoctorDAOTest {

    @Test
    void testDoctorDatabaseOperations() throws Exception {

        DoctorDAO doctorDAO = new DoctorDAO();

        String phone = "9" + String.format(
                "%09d",
                Math.abs(System.nanoTime() % 1_000_000_000L)
        );

        String testName =
                "Integration Test Doctor " + System.nanoTime();

        String email =
                "doctor" + System.nanoTime() + "@example.com";

        Doctor doctor = new Doctor(
                0,
                testName,
                Specialty.GENERAL,
                phone,
                email,
                5,
                750.00
        );

        var ref = new Object() {
            int doctorId = -1;
        };

        try {

            // STEP 1: Add doctor
            ref.doctorId = doctorDAO.add(doctor);

            assertTrue(ref.doctorId > 0,
                    "Generated doctor ID should be positive");

            System.out.println(
                    "Doctor inserted. ID: " + ref.doctorId
            );

            // STEP 2: Find doctor by ID
            Optional<Doctor> result =
                    doctorDAO.findById(ref.doctorId);

            assertTrue(result.isPresent(),
                    "Doctor should be found by ID");

            Doctor savedDoctor = result.get();

            assertEquals(testName, savedDoctor.getName());
            assertEquals(Specialty.GENERAL,
                    savedDoctor.getSpecialty());
            assertEquals(phone, savedDoctor.getPhone());
            assertEquals(email, savedDoctor.getEmail());
            assertEquals(5, savedDoctor.getExperienceYears());
            assertEquals(750.00, savedDoctor.getFee(), 0.001);

            System.out.println("Doctor retrieved by ID!");

            // STEP 3: Search doctor by name
            List<Doctor> nameResults =
                    doctorDAO.searchDoctor(testName);

            int finalDoctorId = ref.doctorId;
            assertTrue(
                    nameResults.stream()
                            .anyMatch(d -> d.getId() == finalDoctorId),
                    "Doctor should be found by name"
            );

            System.out.println("Doctor search by name passed!");

            // STEP 4: Search doctor by specialty
            List<Doctor> specialtyResults =
                    doctorDAO.searchDoctor(Specialty.GENERAL);

            assertTrue(
                    specialtyResults.stream()
                            .anyMatch(d -> d.getId() == ref.doctorId),
                    "Doctor should be found by specialty"
            );

            System.out.println(
                    "Doctor search by specialty passed!"
            );

            // STEP 5: Find all doctors
            List<Doctor> allDoctors = doctorDAO.findAll();

            assertTrue(
                    allDoctors.stream()
                            .anyMatch(d -> d.getId() == ref.doctorId),
                    "Doctor should appear in findAll()"
            );

            System.out.println("Doctor found in findAll()!");

        } finally {

            // STEP 6: Delete test doctor
            if (ref.doctorId > 0) {

                String sql =
                        "DELETE FROM doctor WHERE id = ?";

                try (Connection connection =
                             DBConnection.getInstance().getConnection();
                     PreparedStatement ps =
                             connection.prepareStatement(sql)) {

                    ps.setInt(1, ref.doctorId);
                    ps.executeUpdate();
                }
            }
        }
    }
}
