
package com.healthcare.model;

public class Patient extends Person {

    protected String gender;

    public Patient(int id, String name, int age,
                   String gender, String phone, String email) {

        super(id, name, age, phone, email);

        this.gender = gender;
    }

    public String getGender() {
        return gender;
    }

    public int getPriorityLevel() {
        return 0;
    }

    public PriorityType getPriorityType() {
        return PriorityType.NORMAL;
    }

    @Override
    public String getRole() {
        return "PATIENT";
    }

    @Override
    public String displayDashboard() {
        return "Patient dashboard: book and manage appointments";
    }
}

