
package com.healthcare.dao;

import com.healthcare.model.ConsultationRecord;
import com.healthcare.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsultationRecordDAO {

    public List<ConsultationRecord> findByPatient(int patientId)
            throws SQLException {

        List<ConsultationRecord> records = new ArrayList<>();

        String sql =
                "SELECT cr.* FROM consultation_record cr " +
                        "JOIN appointment a ON cr.appointment_id = a.id " +
                        "WHERE a.patient_id = ? " +
                        "ORDER BY cr.created_at DESC";

        try (Connection con =
                     DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp timestamp = rs.getTimestamp("created_at");

                    records.add(new ConsultationRecord(
                            rs.getInt("id"),
                            rs.getInt("appointment_id"),
                            rs.getString("diagnosis"),
                            rs.getString("prescription"),
                            rs.getString("notes"),
                            timestamp == null
                                    ? null
                                    : timestamp.toLocalDateTime()
                    ));
                }
            }
        }

        return records;
    }
}

