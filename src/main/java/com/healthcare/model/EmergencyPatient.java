
package com.healthcare.model;

public class EmergencyPatient extends Patient {

    public EmergencyPatient(int id, String name, int age,
                            String gender, String phone, String email) {

        super(id, name, age, gender, phone, email);
    }

    @Override
    public int getPriorityLevel() {
        return 2;
    }

    @Override
    public PriorityType getPriorityType() {
        return PriorityType.EMERGENCY;
    }
}

