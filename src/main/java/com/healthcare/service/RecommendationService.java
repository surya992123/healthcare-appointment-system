
package com.healthcare.service;

import com.healthcare.dao.SlotDAO;
import com.healthcare.dao.DoctorDAO;
import com.healthcare.model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class RecommendationService implements Recommendable {

    private final SlotDAO slotDAO = new SlotDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    public Optional<TimeSlot> nextAvailableSlot(
            int doctorId, LocalDate from) throws SQLException {

        for (int i = 0; i < 14; i++) {
            List<TimeSlot> free =
                    slotDAO.findAvailable(doctorId, from.plusDays(i));

            if (!free.isEmpty()) {
                return Optional.of(free.get(0));
            }
        }

        return Optional.empty();
    }

    public List<Doctor> alternativeDoctors(
            Specialty specialty,
            int excludeDoctorId,
            LocalDate date) throws SQLException {

        return doctorDAO.searchDoctor(specialty)
                .stream()
                .filter(d -> d.getId() != excludeDoctorId)
                .filter(d -> {
                    try {
                        return !slotDAO.findAvailable(
                                d.getId(), date).isEmpty();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                })
                .collect(Collectors.toList());
    }

    public List<String> recommend(
            double cancelRate,
            Map<Specialty, Long> bySpecialty) {

        List<String> recommendations = new ArrayList<>();

        if (cancelRate > 20) {
            recommendations.add(
                    "Cancellation rate is high. Enable reminders.");
        }

        bySpecialty.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> recommendations.add(
                        e.getKey() +
                                " is the busiest department."));

        if (recommendations.isEmpty()) {
            recommendations.add("System is running well.");
        }

        return recommendations;
    }

    @Override
    public List<String> recommend() {
        return new ArrayList<>();
    }
}

