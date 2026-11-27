package com.healthcare.model;

public enum Specialty {
    GENERAL("General Medicine"),
    CARDIOLOGY("Cardiology"),
    PAEDIATRICS("Paediatrics"),
    ORTHOPAEDICS("Orthopaedics"),
    DERMATOLOGY("Dermatology");

    private final String label;

    Specialty(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
