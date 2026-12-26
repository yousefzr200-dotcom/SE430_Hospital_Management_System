package com.se430.hms.controller;

import com.se430.hms.model.BloodType;
import com.se430.hms.model.Gender;
import com.se430.hms.model.Page;
import com.se430.hms.model.Patient;
import com.se430.hms.view.Navigator;
import com.se430.hms.view.Tables;
import java.util.List;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

public class PatientController extends PagedController<Patient> {

    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TextField nameField;
    @FXML private TextField nationalIdField;
    @FXML private DatePicker birthDatePicker;
    @FXML private ComboBox<Gender> genderBox;
    @FXML private TextField phoneField;
    @FXML private ComboBox<BloodType> bloodTypeBox;
    @FXML private TextField addressField;

    private long editedId;

    public PatientController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void initialize() {
        Tables.addColumn(table, "Full name", 170, Patient::fullName);
        Tables.addColumn(table, "National ID", 110, Patient::nationalId);
        Tables.addColumn(table, "Born", 100, Patient::dateOfBirth);
        Tables.addColumn(table, "Gender", 80, Patient::gender);
        Tables.addColumn(table, "Phone", 110, Patient::phone);
        Tables.addColumn(table, "Blood", 80, Patient::bloodType);
        Tables.addColumn(table, "Address", 130, Patient::address);
        genderBox.getItems().setAll(Gender.values());
        bloodTypeBox.getItems().setAll(BloodType.values());

        BooleanBinding nothingSelected = table.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(nothingSelected);
        deleteButton.disableProperty().bind(nothingSelected);
        closeForm();
        refresh();
    }

    @FXML
    void add() {
        fillForm(new Patient(0, "", "", null, null, "", BloodType.UNKNOWN, ""));
        openForm("Add patient");
    }

    @FXML
    void edit() {
        fillForm(table.getSelectionModel().getSelectedItem());
        openForm("Edit patient");
    }

    @FXML
    void save() {
        Patient patient = new Patient(editedId, nameField.getText(), nationalIdField.getText(),
                birthDatePicker.getValue(), genderBox.getValue(), phoneField.getText(),
                bloodTypeBox.getValue(), addressField.getText());
        submit(() -> editedId == 0 ? context.patients().add(patient) : context.patients().update(patient));
    }

    @FXML
    void delete() {
        Patient patient = table.getSelectionModel().getSelectedItem();
        if (navigator.confirm("Delete patient " + patient.fullName() + "?")
                && run(() -> context.patients().delete(patient.id()))) {
            closeForm();
            refresh();
        }
    }

    @Override
    protected Page<Patient> loadPage(int number) {
        return context.patients().viewPage(number);
    }

    @Override
    protected List<Patient> findMatches(String keyword) {
        return context.patients().search(keyword);
    }

    private void fillForm(Patient patient) {
        editedId = patient.id();
        nameField.setText(patient.fullName());
        nationalIdField.setText(patient.nationalId());
        birthDatePicker.setValue(patient.dateOfBirth());
        genderBox.setValue(patient.gender());
        phoneField.setText(patient.phone());
        bloodTypeBox.setValue(patient.bloodType());
        addressField.setText(patient.address());
    }
}
