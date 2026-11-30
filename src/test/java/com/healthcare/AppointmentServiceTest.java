
package com.healthcare;

import com.healthcare.dao.DoctorDAO;
import com.healthcare.model.Doctor;
import com.healthcare.model.Specialty;
import com.healthcare.service.AppointmentService;
import com.healthcare.exception.InvalidDateException;
import com.healthcare.util.DBConnection;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class AppointmentServiceTest {

    @Test
    void testBookingPastDateSlot() throws Exception {

        DoctorDAO doctorDAO = new DoctorDAO();
        AppointmentService service = new AppointmentService();

        String unique = String.valueOf(System.nanoTime());

        String phone = "9" + String.format(
                "%09d",
                Math.abs(System.nanoTime() % 1_000_000_000L)
        );

        Doctor doctor = new Doctor(
                0,
                "Test Doctor " + unique,
                Specialty.GENERAL,
                phone,
                "test" + unique + "@example.com",
                5,
                750.00
        );

        int doctorId = -1;
        int slotId = -1;

        try {
            // STEP 1: Create a temporary doctor
            doctorId = doctorDAO.add(doctor);

            assertTrue(doctorId > 0);

            // STEP 2: Create a slot for yesterday
            String sql =
                    "INSERT INTO time_slot " +
                            "(doctor_id, slot_date, start_time, end_time, is_booked) " +
                            "VALUES (?, ?, ?, ?, FALSE)";

            try (Connection con =
                         DBConnection.getInstance().getConnection();
                 PreparedStatement ps =
                         con.prepareStatement(
                                 sql,
                                 PreparedStatement.RETURN_GENERATED_KEYS
                         )) {

                ps.setInt(1, doctorId);
                ps.setDate(2, java.sql.Date.valueOf(
                        LocalDate.now().minusDays(1)
                ));
                ps.setTime(3, java.sql.Time.valueOf(
                        LocalTime.of(10, 0)
                ));
                ps.setTime(4, java.sql.Time.valueOf(
                        LocalTime.of(10, 30)
                ));

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    assertTrue(rs.next());
                    slotId = rs.getInt(1);
                }
            }

            // STEP 3: Attempt to book the past slot
            final int testDoctorId = doctorId;
            final int testSlotId = slotId;

            assertThrows(
                    InvalidDateException.class,
                    () -> service.book(
                            -1,
                            testDoctorId,
                            testSlotId
                    )
            );

        } finally {

            // STEP 4: Delete the temporary slot
            if (slotId > 0) {
                try (Connection con =
                             DBConnection.getInstance().getConnection();
                     PreparedStatement ps = con.prepareStatement(
                             "DELETE FROM time_slot WHERE id = ?"
                     )) {

                    ps.setInt(1, slotId);
                    ps.executeUpdate();
                }
            }

            // STEP 5: Delete the temporary doctor
            if (doctorId > 0) {
                try (Connection con =
                             DBConnection.getInstance().getConnection();
                     PreparedStatement ps = con.prepareStatement(
                             "DELETE FROM doctor WHERE id = ?"
                     )) {

                    ps.setInt(1, doctorId);
                    ps.executeUpdate();
                }
            }
        }
    }
}
