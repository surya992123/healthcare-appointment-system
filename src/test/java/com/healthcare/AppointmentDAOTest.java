
package com.healthcare;

import com.healthcare.dao.AppointmentDAO;
import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.PatientDAO;
import com.healthcare.dao.SlotDAO;
import com.healthcare.exception.InvalidInputException;
import com.healthcare.model.Appointment;
import com.healthcare.model.AppointmentStatus;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.model.Specialty;
import com.healthcare.model.TimeSlot;

import com.healthcare.util.DBConnection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.time.LocalDate;
import java.time.LocalTime;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AppointmentDAOTest {

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final SlotDAO slotDAO = new SlotDAO();

    private int patientId;
    private int doctorId;
    private int slotId;
    private int appointmentId;

    private LocalDate testDate;

    // Create fresh test data before every test
    @BeforeEach
    void setUp() throws SQLException, InvalidInputException {

        // Get the database's current date
        try (Connection c = DBConnection.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT CURDATE()")) {

            assertTrue(rs.next());
            testDate = rs.getDate(1).toLocalDate().plusDays(1);
        }

        // 1. Create test patient
        Patient patient = new Patient(
                0,
                "Appointment Test Patient",
                30,
                "Male",
                uniquePhone(),
                "patient" + System.nanoTime() + "@example.com"
        );

        patientId = patientDAO.add(patient);

        // 2. Create test doctor
        Doctor doctor = new Doctor(
                0,
                "Appointment Test Doctor",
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
                LocalTime.of(10, 15),
                LocalTime.of(10, 45)
        );

        assertTrue(slotDAO.addSlot(slot));

        List<TimeSlot> slots = slotDAO.findByDoctor(doctorId);

        TimeSlot savedSlot = slots.stream()
                .filter(s -> s.getDate().equals(testDate))
                .filter(s -> s.getStart().equals(LocalTime.of(10, 15)))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("Test slot was not created"));

        slotId = savedSlot.getId();

        // 4. Insert test appointment directly into database
        String sql = "INSERT INTO appointment " +
                "(patient_id, doctor_id, slot_id, status, priority_flag) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setInt(3, slotId);
            ps.setString(4, AppointmentStatus.BOOKED.name());
            ps.setBoolean(5, false);

            assertEquals(1, ps.executeUpdate());

            try (ResultSet rs = ps.getGeneratedKeys()) {
                assertTrue(rs.next());
                appointmentId = rs.getInt(1);
            }
        }
    }

    // Test 1: Find appointment using ID
    @Test
    void testFindById() throws SQLException {

        Appointment appointment =
                appointmentDAO.findById(appointmentId);

        assertNotNull(appointment);

        assertEquals(appointmentId, appointment.getId());
        assertEquals(patientId, appointment.getPatientId());
        assertEquals(doctorId, appointment.getDoctorId());
        assertEquals(slotId, appointment.getSlotId());

        assertEquals(
                AppointmentStatus.BOOKED,
                appointment.getStatus()
        );

        assertNotNull(appointment.getBookingTime());

        assertNull(appointmentDAO.findById(-1));

        System.out.println("Appointment found by ID!");
    }

    // Test 2: Find all appointments
    @Test
    void testFindAll() throws SQLException {

        List<Appointment> appointments =
                appointmentDAO.findAll();

        assertNotNull(appointments);

        assertTrue(
                appointments.stream()
                        .anyMatch(a -> a.getId() == appointmentId)
        );

        System.out.println("Appointment found in findAll()!");
    }

    // Test 3: Find appointments belonging to a patient
    @Test
    void testFindByPatient() throws SQLException {

        List<Appointment> appointments =
                appointmentDAO.findByPatient(patientId);

        assertFalse(appointments.isEmpty());

        assertTrue(
                appointments.stream()
                        .anyMatch(a -> a.getId() == appointmentId)
        );

        System.out.println("Patient appointments retrieved!");
    }

    // Test 4: Find appointments for a doctor on a date
    @Test
    void testFindByDoctorAndDate() throws SQLException {

        List<Appointment> appointments =
                appointmentDAO.findByDoctorAndDate(
                        doctorId,
                        testDate
                );

        assertFalse(appointments.isEmpty());

        assertTrue(
                appointments.stream()
                        .anyMatch(a -> a.getId() == appointmentId)
        );

        System.out.println("Doctor appointments retrieved by date!");
    }

    // Test 5: Update appointment status
    @Test
    void testUpdateStatus() throws SQLException {

        boolean updated = appointmentDAO.updateStatus(
                appointmentId,
                AppointmentStatus.CANCELLED
        );

        assertTrue(updated);

        Appointment appointment =
                appointmentDAO.findById(appointmentId);

        assertNotNull(appointment);

        assertEquals(
                AppointmentStatus.CANCELLED,
                appointment.getStatus()
        );

        System.out.println("Appointment status updated!");
    }

    // Test 6: Find all booked appointments for tomorrow
    @Test
    void testFindTomorrow() throws SQLException {

        List<Appointment> appointments =
                appointmentDAO.findTomorrow();

        assertNotNull(appointments);

        assertTrue(
                appointments.stream()
                        .anyMatch(a -> a.getId() == appointmentId)
        );

        System.out.println("Tomorrow's appointments retrieved!");
    }

    // Generate a valid unique 10-digit phone number
    private String uniquePhone() {

        long value = Math.floorMod(
                System.nanoTime(),
                1_000_000_000L
        );

        return "9" + String.format("%09d", value);
    }

    // Delete only the records created by this test
    @AfterEach
    void tearDown() throws SQLException {

        try (Connection c = DBConnection.getInstance().getConnection()) {

            // Delete appointment first
            deleteRecord(c, "appointment", appointmentId);

            // Then delete its time slot
            deleteRecord(c, "time_slot", slotId);

            // Then delete patient and doctor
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

