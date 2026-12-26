package com.se430.hms.view;

/** Every screen of the application and the FXML file that describes it. */
public enum Screen {
    LOGIN("Sign in", "login.fxml"),
    REGISTER("Create account", "register.fxml"),
    MAIN("Hospital Management System", "main.fxml"),
    DASHBOARD("Dashboard", "dashboard.fxml"),
    PATIENTS("Patients", "patients.fxml"),
    DOCTORS("Doctors", "doctors.fxml"),
    DEPARTMENTS("Departments", "departments.fxml"),
    APPOINTMENTS("Appointments", "appointments.fxml"),
    PRESCRIPTIONS("Prescriptions", "prescriptions.fxml"),
    MEDICAL_RECORDS("Medical records", "medical-records.fxml"),
    BILLING("Billing", "billing.fxml"),
    PAYMENTS("Payments", "payments.fxml");

    private final String title;
    private final String fxml;

    Screen(String title, String fxml) {
        this.title = title;
        this.fxml = fxml;
    }

    public String title() {
        return title;
    }

    String fxml() {
        return fxml;
    }
}
