
package com.healthcare.model;

import java.time.LocalDateTime;

public class ConsultationRecord {

    private int id;
    private int appointmentId;
    private String diagnosis;
    private String prescription;
    private String notes;
    private LocalDateTime createdAt;

    public ConsultationRecord(
            int id,
            int appointmentId,
            String diagnosis,
            String prescription,
            String notes,
            LocalDateTime createdAt) {

        this.id = id;
        this.appointmentId = appointmentId;
        this.diagnosis = diagnosis;
        this.prescription = prescription;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getPrescription() {
        return prescription;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

