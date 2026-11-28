
package com.healthcare.service;

import com.healthcare.dao.SlotDAO;
import com.healthcare.model.TimeSlot;
import com.healthcare.model.Appointment;
import com.healthcare.exception.InvalidInputException;
import com.healthcare.exception.InvalidDateException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.PriorityQueue;
import java.util.List;

public class SchedulerService {
    private final PriorityQueue<Appointment> queue =
            new PriorityQueue<>();


    private final SlotDAO slotDAO = new SlotDAO();

    // Generate slots for a doctor on a particular date
    public int generateSlots(int doctorId, LocalDate date,
                             LocalTime start, LocalTime end,
                             int minutes)
            throws InvalidInputException, InvalidDateException, SQLException {

        // Validate duration and time range
        if (minutes <= 0 || !start.isBefore(end)) {
            throw new InvalidInputException(
                    "Invalid time range or duration"
            );
        }

        // Prevent generating slots in the past
        if (date.isBefore(LocalDate.now())) {
            throw new InvalidDateException(
                    "Cannot create slots in the past"
            );
        }

        int created = 0;

        // Generate slots at fixed intervals
        for (LocalTime t = start;
             !t.plusMinutes(minutes).isAfter(end);
             t = t.plusMinutes(minutes)) {

            TimeSlot slot = new TimeSlot(
                    0,
                    doctorId,
                    date,
                    t,
                    t.plusMinutes(minutes),
                    false
            );

            if (slotDAO.addSlot(slot)) {
                created++;
            }
        }

        return created;
    }

    // Generate slots for the next N days
    public int generateForNextDays(int doctorId, int days,
                                   LocalTime start, LocalTime end,
                                   int minutes)
            throws InvalidInputException, InvalidDateException, SQLException {

        if (days <= 0) {
            throw new InvalidInputException(
                    "Number of days must be greater than zero"
            );
        }

        int total = 0;

        for (int i = 0; i < days; i++) {

            LocalDate date = LocalDate.now().plusDays(i);

            total += generateSlots(
                    doctorId,
                    date,
                    start,
                    end,
                    minutes
            );
        }

        return total;
    }
    // Load appointments according to priority
    public void loadPriorityQueue(List<Appointment> appointments) {

        queue.clear();

        for (Appointment a : appointments) {
            queue.add(a);
        }
    }

    // Get the next highest-priority appointment
    public Appointment getNextPatient() {
        return queue.poll();
    }

    // Check whether appointments are remaining
    public boolean hasPatients() {
        return !queue.isEmpty();
    }
}

