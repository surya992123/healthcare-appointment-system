
package com.healthcare.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class TimeSlot {

    private int id;
    private int doctorId;
    private LocalDate date;
    private LocalTime start;
    private LocalTime end;
    private boolean isBooked;

    // Constructor for retrieving an existing slot from database
    public TimeSlot(int id, int doctorId, LocalDate date,
                    LocalTime start, LocalTime end, boolean isBooked) {

        this.id = id;
        this.doctorId = doctorId;
        this.date = date;
        this.start = start;
        this.end = end;
        this.isBooked = isBooked;
    }

    // Constructor for creating a new slot
    public TimeSlot(int doctorId, LocalDate date,
                    LocalTime start, LocalTime end) {

        this.doctorId = doctorId;
        this.date = date;
        this.start = start;
        this.end = end;
        this.isBooked = false;
    }

    public int getId() {
        return id;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStart() {
        return start;
    }

    public LocalTime getEnd() {
        return end;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }
    @Override
    public String toString() {
        return date + " | " + start + " - " + end;
    }
}
