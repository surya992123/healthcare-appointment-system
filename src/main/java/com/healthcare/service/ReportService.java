package com.healthcare.service;
import com.healthcare.dao.AppointmentDAO;
import com.healthcare.dao.DoctorDAO;
import com.healthcare.model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ReportService implements Reportable {

    private final AppointmentDAO apDAO = new AppointmentDAO();
    private final DoctorDAO docDAO = new DoctorDAO();

    // 1. Doctor workload
    public Map<String, Long> doctorWorkload() throws SQLException {

        Map<Integer, String> names = docDAO.findAll().stream()
                .collect(Collectors.toMap(
                        Doctor::getId,
                        Doctor::getName
                ));

        return apDAO.findAll().stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .collect(Collectors.groupingBy(
                        a -> names.get(a.getDoctorId()),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (x, y) -> x,
                        LinkedHashMap::new
                ));
    }

    // 2. Appointments by specialty
    public Map<Specialty, Long> appointmentsBySpecialty()
            throws SQLException {

        Map<Integer, Specialty> spec = docDAO.findAll().stream()
                .collect(Collectors.toMap(
                        Doctor::getId,
                        Doctor::getSpecialty
                ));

        return apDAO.findAll().stream()
                .collect(Collectors.groupingBy(
                        a -> spec.get(a.getDoctorId()),
                        Collectors.counting()
                ));
    }

    // 3. Cancellation rate (pure function)
    public static double cancellationRate(long cancelled, long total) {
        return total == 0 ? 0 : (cancelled * 100.0) / total;
    }

    public double cancellationRate() throws SQLException {

        List<Appointment> all = apDAO.findAll();

        long cancelled = all.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CANCELLED)
                .count();

        return cancellationRate(cancelled, all.size());
    }

    // 4. Daily appointment trend
    public Map<LocalDate, Long> dailyTrend() throws SQLException {

        return apDAO.findAll().stream()
                .collect(Collectors.groupingBy(
                        a -> a.getBookingTime().toLocalDate(),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    // 5. Generate complete summary
    @Override
    public String generateSummary() {

        StringBuilder sb = new StringBuilder();

        try {
            sb.append("\n===== APPOINTMENT REPORT =====\n");

            sb.append("\nDoctor Workload:\n");
            doctorWorkload().forEach((name, count) ->
                    sb.append(name).append(" : ")
                            .append(count).append("\n")
            );

            sb.append("\nAppointments By Specialty:\n");
            appointmentsBySpecialty().forEach((specialty, count) ->
                    sb.append(specialty).append(" : ")
                            .append(count).append("\n")
            );

            sb.append("\nCancellation Rate: ");
            sb.append(String.format("%.2f%%", cancellationRate()));

            sb.append("\n\nDaily Trend:\n");
            dailyTrend().forEach((date, count) ->
                    sb.append(date).append(" : ")
                            .append(count).append("\n")
            );

        } catch (SQLException e) {
            sb.append("\nError generating report: ")
                    .append(e.getMessage());
        }

        return sb.toString();
    }
}


