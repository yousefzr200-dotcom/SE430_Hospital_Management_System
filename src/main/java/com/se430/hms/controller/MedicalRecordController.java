package com.se430.hms.controller;

import com.se430.hms.model.MedicalRecord;
import com.se430.hms.model.MedicalRecord.Visit;
import com.se430.hms.model.Patient;
import com.se430.hms.model.Prescription;
import com.se430.hms.service.OperationResult;
import com.se430.hms.view.Choices;
import com.se430.hms.view.Formats;
import com.se430.hms.view.Navigator;
import com.se430.hms.view.Tables;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MedicalRecordController extends ScreenController {

    @FXML private ComboBox<Patient> patientBox;
    @FXML private Label patientDetails;
    @FXML private Label resultLabel;
    @FXML private VBox visitList;

    public MedicalRecordController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void initialize() {
        Choices.setLabels(patientBox, patient -> patient.fullName() + " (" + patient.nationalId() + ")");
        Choices.setItems(patientBox, context.patients().findAll());
        patientBox.valueProperty().addListener((property, oldPatient, patient) -> showRecord(patient.id()));
    }

    private void showRecord(long patientId) {
        OperationResult<MedicalRecord> result = context.medicalRecords().view(patientId);
        Patient patient = result.value().patient();
        patientDetails.setText("Born %s    Gender %s    Blood type %s    Phone %s".formatted(
                patient.dateOfBirth(), patient.gender(), patient.bloodType(), patient.phone()));
        resultLabel.setText(result.message());
        visitList.getChildren().setAll(result.value().visits().stream().map(this::visitCard).toList());
    }

    private Node visitCard(Visit visit) {
        Label date = new Label(Formats.dateTime(visit.appointment().start()));
        date.getStyleClass().add("card-title");
        HBox header = new HBox(12, date, Tables.badge(visit.appointment().status()));
        VBox card = new VBox(6, header,
                new Label("Dr. " + visit.appointment().doctorName() + ": " + visit.appointment().reason()));
        card.getStyleClass().add("card");
        visit.prescriptions().forEach(prescription ->
                card.getChildren().add(new Label(describe(prescription))));
        return card;
    }

    private static String describe(Prescription prescription) {
        return "Diagnosis: %s.  Medication: %s, %s, for %d day(s).  %s".formatted(
                prescription.diagnosis(), prescription.medication(), prescription.dosage(),
                prescription.durationDays(), prescription.instructions());
    }
}
