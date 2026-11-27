
package com.healthcare.model;

public class SeniorPatient extends Patient {

    public SeniorPatient(int id, String name, int age,
                         String gender, String phone, String email) {

        super(id, name, age, gender, phone, email);
    }

    @Override
    public int getPriorityLevel() {
        return 1;
    }

    @Override
    public PriorityType getPriorityType() {
        return PriorityType.SENIOR;
    }
}

