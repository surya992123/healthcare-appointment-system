
package com.healthcare.model;

import java.time.LocalDateTime;

public class Appointment implements Comparable<Appointment> {

    private int id;
    private int patientId;
    private int doctorId;
    private int slotId;
    private AppointmentStatus status;
    private boolean priorityFlag;
    private LocalDateTime bookingTime;

    // Used by PriorityQueue
    private int priorityLevel;

    // Constructor
    public Appointment(int id, int patientId, int doctorId,
                       int slotId, AppointmentStatus status,
                       boolean priorityFlag, LocalDateTime bookingTime) {

        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.slotId = slotId;
        this.status = status;
        this.priorityFlag = priorityFlag;
        this.bookingTime = bookingTime;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getPatientId() {
        return patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public int getSlotId() {
        return slotId;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public boolean isPriorityFlag() {
        return priorityFlag;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public int getPriorityLevel() {
        return priorityLevel;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public void setPriorityFlag(boolean priorityFlag) {
        this.priorityFlag = priorityFlag;
    }

    public void setBookingTime(LocalDateTime bookingTime) {
        this.bookingTime = bookingTime;
    }

    public void setPriorityLevel(int priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    // PriorityQueue sorting
    // Higher priority number comes first
    // If priority is equal, earlier booking comes first
    @Override
    public int compareTo(Appointment other) {

        int result = Integer.compare(
                other.priorityLevel,
                this.priorityLevel
        );

        if (result == 0) {
            return this.bookingTime.compareTo(other.bookingTime);
        }

        return result;
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id=" + id +
                ", patientId=" + patientId +
                ", doctorId=" + doctorId +
                ", slotId=" + slotId +
                ", status=" + status +
                ", priorityLevel=" + priorityLevel +
                ", bookingTime=" + bookingTime +
                '}';
    }
}


