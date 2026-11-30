
package com.healthcare;

import com.healthcare.dao.ConsultationRecordDAO;
import com.healthcare.dao.PatientDAO;
import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.SlotDAO;
import com.healthcare.exception.InvalidInputException;
import com.healthcare.model.*;
import com.healthcare.util.DBConnection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ConsultationRecordDAOTest {

    private final ConsultationRecordDAO recordDAO =
            new ConsultationRecordDAO();

    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final SlotDAO slotDAO = new SlotDAO();

    private int patientId;
    private int doctorId;
    private int slotId;
    private int appointmentId;
    private int recordId;

    @BeforeEach
    void setUp() throws SQLException, InvalidInputException {

        LocalDate testDate = LocalDate.now().plusDays(1);

        // 1. Create test patient
        Patient patient = new Patient(
                0,
                "Consultation Test Patient",
                30,
                "Male",
                uniquePhone(),
                "patient" + System.nanoTime() + "@example.com"
        );

        patientId = patientDAO.add(patient);

        // 2. Create test doctor
        Doctor doctor = new Doctor(
                0,
                "Consultation Test Doctor",
                Specialty.GENERAL,
                uniquePhone(),
                "doctor" + System.nanoTime() + "@example.com",
                5,
                750.00
        );

        doctorId = doctorDAO.add(doctor);

        // 3. Create test time slot
        TimeSlot slot = new TimeSlot(
                doctorId,
                testDate,
                LocalTime.of(11, 15),
                LocalTime.of(11, 45)
        );

        assertTrue(slotDAO.addSlot(slot));

        TimeSlot savedSlot = slotDAO.findByDoctor(doctorId)
                .stream()
                .filter(s -> s.getDate().equals(testDate))
                .filter(s -> s.getStart().equals(LocalTime.of(11, 15)))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("Test slot not found"));

        slotId = savedSlot.getId();

        // 4. Create test appointment
        String appointmentSQL =
                "INSERT INTO appointment " +
                        "(patient_id, doctor_id, slot_id, status, priority_flag) " +
                        "VALUES (?, ?, ?, ?, ?)";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                     appointmentSQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setInt(3, slotId);
            ps.setString(4, AppointmentStatus.COMPLETED.name());
            ps.setBoolean(5, false);

            assertEquals(1, ps.executeUpdate());

            try (ResultSet rs = ps.getGeneratedKeys()) {
                assertTrue(rs.next());
                appointmentId = rs.getInt(1);
            }
        }

        // 5. Create test consultation record
        String recordSQL =
                "INSERT INTO consultation_record " +
                        "(appointment_id, diagnosis, prescription, notes) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                     recordSQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, appointmentId);
            ps.setString(2, "Common Cold");
            ps.setString(3, "Paracetamol");
            ps.setString(4, "Patient advised to rest");

            assertEquals(1, ps.executeUpdate());

            try (ResultSet rs = ps.getGeneratedKeys()) {
                assertTrue(rs.next());
                recordId = rs.getInt(1);
            }
        }
    }

    // Test 1: Find consultation records belonging to a patient
    @Test
    void testFindByPatient() throws SQLException {

        List<ConsultationRecord> records =
                recordDAO.findByPatient(patientId);

        assertFalse(records.isEmpty());

        ConsultationRecord record = records.stream()
                .filter(r -> r.getId() == recordId)
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("Consultation record not found"));

        assertEquals(appointmentId, record.getAppointmentId());

        assertEquals("Common Cold", record.getDiagnosis());

        assertEquals("Paracetamol", record.getPrescription());

        assertEquals(
                "Patient advised to rest",
                record.getNotes()
        );

        assertNotNull(record.getCreatedAt());

        // Verify empty result for a patient without records
        List<ConsultationRecord> emptyRecords =
                recordDAO.findByPatient(-1);

        assertTrue(emptyRecords.isEmpty());

        System.out.println(
                "Consultation records retrieved successfully!"
        );
    }

    private String uniquePhone() {

        long value = Math.floorMod(
                System.nanoTime(),
                1_000_000_000L
        );

        return "9" + String.format("%09d", value);
    }

    // Clean up only records created by this test
    @AfterEach
    void tearDown() throws SQLException {

        try (Connection c = DBConnection.getInstance().getConnection()) {

            // Delete consultation record first
            deleteRecord(c, "consultation_record", recordId);

            // Delete appointment
            deleteRecord(c, "appointment", appointmentId);

            // Delete time slot
            deleteRecord(c, "time_slot", slotId);

            // Delete patient and doctor
            deleteRecord(c, "patient", patientId);
            deleteRecord(c, "doctor", doctorId);
        }
    }

    private void deleteRecord(
            Connection c,
            String table,
            int id
    ) throws SQLException {

        if (id <= 0) {
            return;
        }

        String sql = "DELETE FROM " + table + " WHERE id = ?";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}

