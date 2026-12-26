package com.se430.hms.model;

public enum Gender {
    FEMALE("Female"),
    MALE("Male");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
