package com.se430.hms.controller;

import com.se430.hms.model.Department;
import com.se430.hms.model.Doctor;
import com.se430.hms.model.Page;
import com.se430.hms.util.Money;
import com.se430.hms.util.NumberParser;
import com.se430.hms.view.Choices;
import com.se430.hms.view.Navigator;
import com.se430.hms.view.Tables;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

public class DoctorController extends PagedController<Doctor> {

    @FXML private Button editButton;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private ComboBox<Department> departmentBox;
    @FXML private TextField specializationField;
    @FXML private TextField feeField;

    private long editedId;

    public DoctorController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void initialize() {
        Tables.addColumn(table, "Full name", 120, Doctor::fullName);
        Tables.addColumn(table, "Department", 105, doctor -> doctor.department().name());
        Tables.addColumn(table, "Specialization", 165, Doctor::specialization);
        Tables.addColumn(table, "Phone", 105, Doctor::phone);
        Tables.addColumn(table, "Email", 185, Doctor::email);
        Tables.addColumn(table, "Fee", 65, doctor -> Money.format(doctor.consultationFee()));
        Choices.setLabels(departmentBox, Department::name);

        editButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        closeForm();
        refresh();
    }

    @FXML
    void add() {
        editedId = 0;
        fillForm("", "", "", null, "", "");
        openForm("Add doctor");
    }

    @FXML
    void edit() {
        Doctor doctor = table.getSelectionModel().getSelectedItem();
        editedId = doctor.id();
        fillForm(doctor.fullName(), doctor.email(), doctor.phone(), doctor.department(),
                doctor.specialization(), Money.format(doctor.consultationFee()));
        openForm("Edit doctor");
    }

    @FXML
    void save() {
        submit(() -> {
            Doctor doctor = new Doctor(editedId, nameField.getText(), emailField.getText(),
                    phoneField.getText(), departmentBox.getValue(), specializationField.getText(),
                    NumberParser.decimal("Consultation fee", feeField.getText()));
            return editedId == 0 ? context.doctors().add(doctor) : context.doctors().update(doctor);
        });
    }

    @Override
    protected Page<Doctor> loadPage(int number) {
        return context.doctors().viewPage(number);
    }

    @Override
    protected List<Doctor> findMatches(String keyword) {
        return context.doctors().search(keyword);
    }

    private void fillForm(String name, String email, String phone, Department department,
                          String specialization, String fee) {
        Choices.setItems(departmentBox, context.departments().findAll());
        nameField.setText(name);
        emailField.setText(email);
        phoneField.setText(phone);
        departmentBox.setValue(department);
        specializationField.setText(specialization);
        feeField.setText(fee);
    }
}
