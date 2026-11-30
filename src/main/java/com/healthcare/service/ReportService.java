package com.healthcare.service;
import java.time.temporal.ChronoUnit;
import com.healthcare.dao.AppointmentDAO;
import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.SlotDAO;
import com.healthcare.model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ReportService implements Reportable {

    private final AppointmentDAO apDAO = new AppointmentDAO();
    private final DoctorDAO docDAO = new DoctorDAO();
    private final SlotDAO slotDAO = new SlotDAO();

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

    /**
     * Calculates the number of unique patients
     * who have completed appointments.
     *
     * @return number of unique patients served
     * @throws SQLException if a database error occurs
     */

    // 4. Patients served (unique patients with completed appointments)
    public long patientsServed() throws SQLException {

        Set<Integer> patients = new HashSet<>();

        for (Appointment a : apDAO.findAll()) {
            if (a.getStatus() == AppointmentStatus.COMPLETED) {
                patients.add(a.getPatientId());
            }
        }

        return patients.size();
    }

    // 5. Average waiting days
    public double averageWaitingDays() throws SQLException {

        long totalDays = 0;
        long count = 0;

        for (Appointment a : apDAO.findAll()) {

            if (a.getStatus() == AppointmentStatus.CANCELLED) {
                continue;
            }

            TimeSlot slot = slotDAO.findById(a.getSlotId());

            if (slot != null && a.getBookingTime() != null) {

                long days = ChronoUnit.DAYS.between(
                        a.getBookingTime().toLocalDate(),
                        slot.getDate()
                );

                if (days >= 0) {
                    totalDays += days;
                    count++;
                }
            }
        }

        return count == 0 ? 0 : (double) totalDays / count;
    }

    // 6. Priority appointments currently booked
    public long priorityAppointments() throws SQLException {

        return apDAO.findAll().stream()
                .filter(a -> a.getStatus() == AppointmentStatus.BOOKED)
                .filter(Appointment::isPriorityFlag)
                .count();
    }

// 7. Cancellation rate is already implemented above.
// Reuse cancellationRate() rather than creating another method.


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


