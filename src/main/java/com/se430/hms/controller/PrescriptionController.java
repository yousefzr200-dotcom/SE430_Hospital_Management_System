package com.se430.hms.controller;

import com.se430.hms.model.Appointment;
import com.se430.hms.model.Prescription;
import com.se430.hms.util.NumberParser;
import com.se430.hms.util.Validator;
import com.se430.hms.view.Choices;
import com.se430.hms.view.Formats;
import com.se430.hms.view.Navigator;
import com.se430.hms.view.Tables;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class PrescriptionController extends FormController {

    @FXML private TableView<Prescription> table;
    @FXML private ComboBox<Appointment> appointmentBox;
    @FXML private TextField diagnosisField;
    @FXML private TextField medicationField;
    @FXML private TextField dosageField;
    @FXML private TextField durationField;
    @FXML private TextArea instructionsField;

    public PrescriptionController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void initialize() {
        Tables.addColumn(table, "Issued", 95, Prescription::issuedOn);
        Tables.addColumn(table, "Visit", 55, Prescription::appointmentId);
        Tables.addColumn(table, "Diagnosis", 130, Prescription::diagnosis);
        Tables.addColumn(table, "Medication", 105, Prescription::medication);
        Tables.addColumn(table, "Dosage", 155, Prescription::dosage);
        Tables.addColumn(table, "Days", 55, Prescription::durationDays);
        Tables.addColumn(table, "Instructions", 165, Prescription::instructions);
        Choices.setLabels(appointmentBox, Formats::appointment);
        closeForm();
        refresh();
    }

    @FXML
    void add() {
        Choices.setItems(appointmentBox, context.appointments().findNotCancelled());
        appointmentBox.setValue(null);
        diagnosisField.clear();
        medicationField.clear();
        dosageField.clear();
        durationField.clear();
        instructionsField.clear();
        openForm("Add prescription");
    }

    @FXML
    void save() {
        submit(() -> context.prescriptions().add(
                Validator.required("Appointment", appointmentBox.getValue()).id(),
                diagnosisField.getText(),
                medicationField.getText(),
                dosageField.getText(),
                NumberParser.integer("Duration in days", durationField.getText()),
                instructionsField.getText()));
    }

    @Override
    protected void refresh() {
        table.getItems().setAll(context.prescriptions().findAll());
    }
}
