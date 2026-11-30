
package com.healthcare;

import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.SlotDAO;
import com.healthcare.exception.InvalidInputException;
import com.healthcare.model.Doctor;
import com.healthcare.model.Specialty;
import com.healthcare.model.TimeSlot;

import com.healthcare.util.DBConnection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SlotDAOTest {

    private final SlotDAO slotDAO = new SlotDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    private int doctorId;
    private int slotId;

    private LocalDate testDate;

    @BeforeEach
    void setUp() throws SQLException, InvalidInputException {

        // Create a unique test doctor
        Doctor doctor = new Doctor(
                0,
                "Slot Test Doctor",
                Specialty.GENERAL,
                uniquePhone(),
                "slotdoctor" + System.nanoTime() + "@example.com",
                5,
                750.00
        );

        doctorId = doctorDAO.add(doctor);

        testDate = LocalDate.now().plusDays(2);
    }

    // Test 1: Add a new time slot
    @Test
    void testAddSlot() throws SQLException {

        TimeSlot slot = createSlot(
                LocalTime.of(9, 0),
                LocalTime.of(9, 30)
        );

        boolean added = slotDAO.addSlot(slot);

        assertTrue(added);

        // Duplicate slot should not be inserted
        boolean duplicate = slotDAO.addSlot(slot);

        assertFalse(duplicate);

        System.out.println("Time slot added successfully!");
    }

    // Test 2: Find available slots
    @Test
    void testFindAvailable() throws SQLException {

        TimeSlot slot = createSlot(
                LocalTime.of(10, 0),
                LocalTime.of(10, 30)
        );

        assertTrue(slotDAO.addSlot(slot));

        List<TimeSlot> slots =
                slotDAO.findAvailable(doctorId, testDate);

        assertFalse(slots.isEmpty());

        assertTrue(
                slots.stream()
                        .anyMatch(s ->
                                s.getStart().equals(LocalTime.of(10, 0)))
        );

        System.out.println("Available slots retrieved!");
    }

    // Test 3: Find slots belonging to a doctor
    @Test
    void testFindByDoctor() throws SQLException {

        TimeSlot slot = createSlot(
                LocalTime.of(11, 0),
                LocalTime.of(11, 30)
        );

        assertTrue(slotDAO.addSlot(slot));

        List<TimeSlot> slots =
                slotDAO.findByDoctor(doctorId);

        assertFalse(slots.isEmpty());

        assertTrue(
                slots.stream()
                        .anyMatch(s ->
                                s.getStart().equals(LocalTime.of(11, 0)))
        );

        System.out.println("Doctor's slots retrieved!");
    }

    // Test 4: Find slot using ID
    @Test
    void testFindById() throws SQLException {

        TimeSlot slot = createSlot(
                LocalTime.of(12, 0),
                LocalTime.of(12, 30)
        );

        assertTrue(slotDAO.addSlot(slot));

        TimeSlot savedSlot = slotDAO.findByDoctor(doctorId)
                .stream()
                .filter(s -> s.getStart().equals(LocalTime.of(12, 0)))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("Slot not found"));

        slotId = savedSlot.getId();

        TimeSlot found = slotDAO.findById(slotId);

        assertNotNull(found);

        assertEquals(slotId, found.getId());
        assertEquals(doctorId, found.getDoctorId());
        assertEquals(testDate, found.getDate());
        assertEquals(LocalTime.of(12, 0), found.getStart());

        assertNull(slotDAO.findById(-1));

        System.out.println("Slot found by ID!");
    }

    private TimeSlot createSlot(
            LocalTime start,
            LocalTime end
    ) {

        return new TimeSlot(
                doctorId,
                testDate,
                start,
                end
        );
    }

    private String uniquePhone() {

        long value = Math.floorMod(
                System.nanoTime(),
                1_000_000_000L
        );

        return "9" + String.format("%09d", value);
    }

    @AfterEach
    void tearDown() throws SQLException {

        try (Connection c =
                     DBConnection.getInstance().getConnection()) {

            // Delete only slots belonging to this test doctor
            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM time_slot WHERE doctor_id = ?")) {

                ps.setInt(1, doctorId);
                ps.executeUpdate();
            }

            // Delete test doctor
            if (doctorId > 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM doctor WHERE id = ?")) {

                    ps.setInt(1, doctorId);
                    ps.executeUpdate();
                }
            }
        }
    }
}

