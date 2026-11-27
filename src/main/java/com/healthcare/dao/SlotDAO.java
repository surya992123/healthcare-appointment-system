
package com.healthcare.dao;

import com.healthcare.model.TimeSlot;
import com.healthcare.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class SlotDAO {

    // Add a new time slot
    public boolean addSlot(TimeSlot s) throws SQLException {

        String sql = "INSERT IGNORE INTO time_slot " +
                "(doctor_id, slot_date, start_time, end_time) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, s.getDoctorId());
            ps.setDate(2, java.sql.Date.valueOf(s.getDate()));
            ps.setTime(3, java.sql.Time.valueOf(s.getStart()));
            ps.setTime(4, java.sql.Time.valueOf(s.getEnd()));

            return ps.executeUpdate() > 0;
        }
    }

    // Find all available slots for a particular doctor on a date
    public List<TimeSlot> findAvailable(int doctorId, LocalDate date)
            throws SQLException {

        String sql = "SELECT * FROM time_slot " +
                "WHERE doctor_id = ? " +
                "AND slot_date = ? " +
                "AND is_booked = FALSE " +
                "ORDER BY start_time";

        List<TimeSlot> list = new ArrayList<>();

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ps.setDate(2, java.sql.Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }

        return list;
    }

    // Find all slots belonging to a particular doctor
    public List<TimeSlot> findByDoctor(int doctorId)
            throws SQLException {

        String sql = "SELECT * FROM time_slot " +
                "WHERE doctor_id = ? " +
                "ORDER BY slot_date, start_time";

        List<TimeSlot> list = new ArrayList<>();

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }

        return list;
    }

    // Find a slot using its ID
    public TimeSlot findById(int slotId)
            throws SQLException {

        String sql = "SELECT * FROM time_slot WHERE id = ?";

        try (Connection c = DBConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, slotId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return map(rs);
                }
            }
        }

        return null;
    }

    // Convert database ResultSet into TimeSlot object
    private TimeSlot map(ResultSet rs) throws SQLException {

        return new TimeSlot(
                rs.getInt("id"),
                rs.getInt("doctor_id"),
                rs.getDate("slot_date").toLocalDate(),
                rs.getTime("start_time").toLocalTime(),
                rs.getTime("end_time").toLocalTime(),
                rs.getBoolean("is_booked")
        );
    }
}


