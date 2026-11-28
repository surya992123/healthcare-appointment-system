
package com.healthcare.dao;

import com.healthcare.model.Appointment;
import com.healthcare.model.AppointmentStatus;
import com.healthcare.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    // 1. Find appointment using ID
    public Appointment findById(int id) throws SQLException {

        String sql = "SELECT * FROM appointment WHERE id = ?";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return map(rs);
                }
            }
        }

        return null;
    }

    // 2. Find all appointments
    public List<Appointment> findAll() throws SQLException {

        List<Appointment> list = new ArrayList<>();

        String sql = "SELECT * FROM appointment ORDER BY booked_on DESC";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }
        }

        return list;
    }

    // 3. Find appointments belonging to a patient
    public List<Appointment> findByPatient(int patientId)
            throws SQLException {

        List<Appointment> list = new ArrayList<>();

        String sql = "SELECT * FROM appointment WHERE patient_id = ? " +
                "ORDER BY booked_on DESC";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }

        return list;
    }

    // 4. Find appointments for a doctor on a particular date
    public List<Appointment> findByDoctorAndDate(
            int doctorId, java.time.LocalDate date)
            throws SQLException {

        List<Appointment> list = new ArrayList<>();

        String sql = "SELECT a.* FROM appointment a " +
                "JOIN time_slot ts ON a.slot_id = ts.id " +
                "WHERE a.doctor_id = ? AND ts.slot_date = ? " +
                "ORDER BY ts.start_time";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ps.setDate(2, Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }

        return list;
    }

    // 5. Update appointment status
    public boolean updateStatus(int appointmentId,
                                AppointmentStatus status)
            throws SQLException {

        String sql = "UPDATE appointment SET status = ? WHERE id = ?";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, appointmentId);

            return ps.executeUpdate() > 0;
        }
    }

    // 6. Find all booked appointments for tomorrow
    public List<Appointment> findTomorrow() throws SQLException {

        List<Appointment> list = new ArrayList<>();

        String sql = "SELECT a.* FROM appointment a " +
                "JOIN time_slot ts ON a.slot_id = ts.id " +
                "WHERE ts.slot_date = CURDATE() + INTERVAL 1 DAY " +
                "AND a.status = 'BOOKED' " +
                "ORDER BY ts.start_time";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }
        }

        return list;
    }

    // 7. Map database record into Appointment object
    private Appointment map(ResultSet rs) throws SQLException {

        Timestamp bookedOn = rs.getTimestamp("booked_on");

        return new Appointment(
                rs.getInt("id"),
                rs.getInt("patient_id"),
                rs.getInt("doctor_id"),
                rs.getInt("slot_id"),
                AppointmentStatus.valueOf(rs.getString("status")),
                rs.getBoolean("priority_flag"),
                bookedOn.toLocalDateTime()
        );
    }



}

