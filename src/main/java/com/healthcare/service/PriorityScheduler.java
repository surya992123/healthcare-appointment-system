
package com.healthcare.service;

import com.healthcare.model.Appointment;
import com.healthcare.model.Patient;
import com.healthcare.model.PriorityType;

import java.util.PriorityQueue;
import java.util.Comparator;

public class PriorityScheduler {

    private final PriorityQueue<Appointment> queue;

    public PriorityScheduler() {

        queue = new PriorityQueue<>(
                Comparator
                        .comparingInt(this::getPriority)
                        .thenComparing(Appointment::getBookingTime)
        );
    }

    private int getPriority(Appointment appointment) {

        switch (appointment.getPriorityLevel()) {
            case 3:
                return 1; // Emergency
            case 2:
                return 2; // Senior
            default:
                return 3; // Normal
        }
    }

    public void addAppointment(Appointment appointment) {
        queue.offer(appointment);
    }

    public Appointment getNextAppointment() {
        return queue.poll();
    }

    public boolean hasAppointments() {
        return !queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }

    public void clear() {
        queue.clear();
    }
}

