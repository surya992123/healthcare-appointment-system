
package com.healthcare.model;

public class Doctor extends Person {

    private Specialty specialty;
    private int experienceYears;
    private double fee;

    public Doctor(int id, String name, Specialty specialty,
                  String phone, String email,
                  int experienceYears, double fee) {

        super(id, name, 0, phone, email);

        this.specialty = specialty;
        this.experienceYears = experienceYears;
        this.fee = fee;
    }

    public Specialty getSpecialty() {
        return specialty;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public double getFee() {
        return fee;
    }

    @Override
    public String getRole() {
        return "DOCTOR";
    }

    @Override
    public String displayDashboard() {
        return "Doctor dashboard: today's schedule and consultations";
    }

    @Override
    public String toString() {
        return name + " (" + specialty + ")";
    }
}

