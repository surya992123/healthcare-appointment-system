
package com.healthcare.service;
import java.time.LocalTime;

import com.healthcare.dao.PatientDAO;
import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.SlotDAO;

import com.healthcare.model.*;

import com.healthcare.util.DBConnection;
import com.healthcare.exception.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class AppointmentService {

    private final PatientDAO patientDAO = new PatientDAO();

    // Optional JVM-level lock for each slot
    private final ConcurrentHashMap<Integer, ReentrantLock> slotLocks =
            new ConcurrentHashMap<>();

    // ==========================================
    // 1. BOOK APPOINTMENT
    // ==========================================

    public Appointment book(int patientId, int doctorId, int slotId)
            throws SlotUnavailableException,
            InvalidDateException,
            RecordNotFoundException,
            SQLException {

        ReentrantLock lock = slotLocks.computeIfAbsent(
                slotId, k -> new ReentrantLock()
        );

        lock.lock();

        Connection con = null;

        try {
            con = DBConnection.getInstance().getConnection();
            con.setAutoCommit(false);

            Appointment appointment = bookInternal(
                    con, patientId, doctorId, slotId
            );

            con.commit();

            return appointment;

        } catch (SlotUnavailableException | InvalidDateException |
                 RecordNotFoundException | SQLException e) {

            rollbackQuietly(con);
            throw e;

        } finally {
            closeQuietly(con);
            lock.unlock();
        }
    }

    // ==========================================
    // 2. INTERNAL BOOKING METHOD
    // ==========================================

    private Appointment bookInternal(
            Connection con,
            int patientId,
            int doctorId,
            int slotId)
            throws SlotUnavailableException,
            InvalidDateException,
            RecordNotFoundException,
            SQLException {

        // STEP 1: Lock and check the slot

        String slotSQL =
                "SELECT slot_date, start_time, is_booked " +
                        "FROM time_slot " +
                        "WHERE id = ? AND doctor_id = ? " +
                        "FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(slotSQL)) {

            ps.setInt(1, slotId);
            ps.setInt(2, doctorId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new RecordNotFoundException(
                            "Slot not found for this doctor"
                    );
                }

                LocalDate slotDate =
                        rs.getDate("slot_date").toLocalDate();

                LocalTime slotStart =
                        rs.getTime("start_time").toLocalTime();

// Check whether the slot has already started or passed
                LocalDateTime slotDateTime =
                        LocalDateTime.of(slotDate, slotStart);

                if (!slotDateTime.isAfter(LocalDateTime.now())) {
                    throw new InvalidDateException(
                            "Cannot book a slot that has already started or passed"
                    );
                }

                if (rs.getBoolean("is_booked")) {
                    throw new SlotUnavailableException(
                            "Slot already booked"
                    );
                }
                if (slotDate.isBefore(LocalDate.now())) {
                    throw new InvalidDateException(
                            "Cannot book a past slot"
                    );
                }

                if (rs.getBoolean("is_booked")) {
                    throw new SlotUnavailableException(
                            "Slot already booked"
                    );
                }
            }
        }

        // STEP 2: Check patient existence and priority

        Optional<Patient> optionalPatient =
                patientDAO.findById(patientId);

        Patient patient = optionalPatient.orElseThrow(
                () -> new RecordNotFoundException(
                        "Patient not found"
                )
        );

        boolean priority =
                patient.getPriorityType() != PriorityType.NORMAL;

        // STEP 3: Mark slot as booked

        String updateSQL =
                "UPDATE time_slot SET is_booked = TRUE WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(updateSQL)) {

            ps.setInt(1, slotId);

            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Slot not found");
            }
        }

        // STEP 4: Insert appointment

        String insertSQL =
                "INSERT INTO appointment " +
                        "(patient_id, doctor_id, slot_id, priority_flag) " +
                        "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                insertSQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setInt(3, slotId);
            ps.setBoolean(4, priority);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (!rs.next()) {
                    throw new SQLException(
                            "Failed to generate appointment ID"
                    );
                }

                return new Appointment(
                        rs.getInt(1),
                        patientId,
                        doctorId,
                        slotId,
                        AppointmentStatus.BOOKED,
                        priority,
                        LocalDateTime.now()
                );
            }
        }
    }

    // ==========================================
    // 3. CANCEL APPOINTMENT
    // ==========================================

    public void cancel(int appointmentId, int patientId)
            throws RecordNotFoundException,
            InvalidInputException,
            SQLException {

        Connection con = null;

        try {
            con = DBConnection.getInstance().getConnection();
            con.setAutoCommit(false);

            cancelInternal(con, appointmentId, patientId);

            con.commit();

        } catch (RecordNotFoundException | InvalidInputException |
                 SQLException e) {

            rollbackQuietly(con);
            throw e;

        } finally {
            closeQuietly(con);
        }
    }

    private void cancelInternal(
            Connection con,
            int appointmentId,
            int patientId)
            throws RecordNotFoundException,
            InvalidInputException,
            SQLException {

        int slotId;

        String sql =
                "SELECT slot_id, status, patient_id " +
                        "FROM appointment WHERE id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, appointmentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new RecordNotFoundException(
                            "Appointment not found"
                    );
                }

                if (rs.getInt("patient_id") != patientId) {
                    throw new InvalidInputException(
                            "You can cancel only your own appointment"
                    );
                }

                if (!"BOOKED".equals(rs.getString("status"))) {
                    throw new InvalidInputException(
                            "Only BOOKED appointments can be cancelled"
                    );
                }

                slotId = rs.getInt("slot_id");
            }
        }

        // Update appointment status

        exec(con,
                "UPDATE appointment SET status = 'CANCELLED' WHERE id = ?",
                appointmentId);

        // Release the time slot

        exec(con,
                "UPDATE time_slot SET is_booked = FALSE WHERE id = ?",
                slotId);
    }

    // ==========================================
    // 4. RESCHEDULE APPOINTMENT
    // ==========================================

    public Appointment reschedule(
            int appointmentId,
            int patientId,
            int doctorId,
            int newSlotId)
            throws RecordNotFoundException,
            InvalidInputException,
            SlotUnavailableException,
            InvalidDateException,
            SQLException {

        Connection con = null;

        try {
            con = DBConnection.getInstance().getConnection();
            con.setAutoCommit(false);

            // Cancel old appointment
            cancelInternal(con, appointmentId, patientId);

            // Book new appointment
            Appointment appointment = bookInternal(
                    con, patientId, doctorId, newSlotId
            );

            con.commit();

            return appointment;

        } catch (RecordNotFoundException | InvalidInputException |
                 SlotUnavailableException | InvalidDateException |
                 SQLException e) {

            rollbackQuietly(con);
            throw e;

        } finally {
            closeQuietly(con);
        }
    }

    // ==========================================
    // 5. COMPLETE APPOINTMENT
    // ==========================================

    public void complete(
            int appointmentId,
            String diagnosis,
            String prescription,
            String notes)
            throws SQLException, RecordNotFoundException {

        Connection con = null;

        try {
            con = DBConnection.getInstance().getConnection();
            con.setAutoCommit(false);

            int rows = exec(
                    con,
                    "UPDATE appointment SET status = 'COMPLETED' " +
                            "WHERE id = ? AND status = 'BOOKED'",
                    appointmentId
            );

            if (rows == 0) {
                throw new RecordNotFoundException(
                        "No BOOKED appointment with this ID"
                );
            }

            String sql =
                    "INSERT INTO consultation_record " +
                            "(appointment_id, diagnosis, prescription, notes) " +
                            "VALUES (?, ?, ?, ?)";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, appointmentId);
                ps.setString(2, diagnosis);
                ps.setString(3, prescription);
                ps.setString(4, notes);

                ps.executeUpdate();
            }

            con.commit();

        } catch (SQLException | RecordNotFoundException e) {

            rollbackQuietly(con);
            throw e;

        } finally {
            closeQuietly(con);
        }
    }

    // ==========================================
    // 6. METHOD OVERLOADING
    // ==========================================

    // Book using a specific doctor and slot
    public Appointment bookAppointment(
            int patientId,
            int doctorId,
            int slotId)
            throws SlotUnavailableException,
            InvalidDateException,
            RecordNotFoundException,
            SQLException {

        return book(patientId, doctorId, slotId);
    }

    // Automatically select a doctor and available slot
    public Appointment bookAppointment(
            int patientId,
            Specialty specialty,
            LocalDate date)
            throws Exception {

        DoctorDAO doctorDAO = new DoctorDAO();
        SlotDAO slotDAO = new SlotDAO();

        List<Doctor> doctors =
                doctorDAO.searchDoctor(specialty);

        for (Doctor doctor : doctors) {

            List<TimeSlot> freeSlots =
                    slotDAO.findAvailable(doctor.getId(), date);

            for (TimeSlot slot : freeSlots) {

                try {
                    return book(
                            patientId,
                            doctor.getId(),
                            slot.getId()
                    );

                } catch (SlotUnavailableException e) {
                    // Someone else booked this slot.
                    // Try the next available slot.
                }
            }
        }

        throw new SlotUnavailableException(
                "No free slot for " + specialty + " on " + date
        );
    }

    // ==========================================
    // 7. HELPER METHODS
    // ==========================================

    private int exec(
            Connection con,
            String sql,
            int param) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, param);

            return ps.executeUpdate();
        }
    }

    private void rollbackQuietly(Connection con) {

        try {
            if (con != null) {
                con.rollback();
            }
        } catch (SQLException ignored) {
        }
    }

    private void closeQuietly(Connection con) {

        try {
            if (con != null) {
                con.close();
            }
        } catch (SQLException ignored) {
        }
    }
}

