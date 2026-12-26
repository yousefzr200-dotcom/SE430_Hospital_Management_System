package com.se430.hms.controller;

import com.se430.hms.model.Appointment;
import com.se430.hms.model.Doctor;
import com.se430.hms.model.Patient;
import com.se430.hms.service.AppointmentService;
import com.se430.hms.service.OperationResult;
import com.se430.hms.util.Validator;
import com.se430.hms.view.Choices;
import com.se430.hms.view.Formats;
import com.se430.hms.view.Navigator;
import com.se430.hms.view.Tables;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

public class AppointmentController extends FormController {

    @FXML private TableView<Appointment> table;
    @FXML private Button editButton;
    @FXML private Button cancelButton;
    @FXML private ComboBox<Patient> patientBox;
    @FXML private ComboBox<Doctor> doctorBox;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<LocalTime> timeBox;
    @FXML private TextArea reasonField;

    /** The appointment being edited, or {@code null} while booking a new one. */
    private Appointment edited;

    public AppointmentController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void initialize() {
        Tables.addColumn(table, "ID", 45, Appointment::id);
        Tables.addColumn(table, "Date and time", 150, a -> Formats.dateTime(a.start()));
        Tables.addColumn(table, "Patient", 150, Appointment::patientName);
        Tables.addColumn(table, "Doctor", 130, Appointment::doctorName);
        Tables.addColumn(table, "Reason", 190, Appointment::reason);
        Tables.addStatusColumn(table, 110, Appointment::status);
        Choices.setLabels(patientBox, patient -> patient.fullName() + " (" + patient.nationalId() + ")");
        Choices.setLabels(doctorBox, doctor -> doctor.fullName() + ", " + doctor.department().name());
        Choices.setItems(timeBox, AppointmentService.dailySlots());

        BooleanBinding nothingSelected = table.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(nothingSelected);
        cancelButton.disableProperty().bind(nothingSelected);
        closeForm();
        refresh();
    }

    @FXML
    void add() {
        edited = null;
        loadChoices();
        patientBox.setValue(null);
        patientBox.setDisable(false);
        doctorBox.setValue(null);
        datePicker.setValue(null);
        timeBox.setValue(null);
        reasonField.clear();
        openForm("Book appointment");
    }

    @FXML
    void edit() {
        edited = table.getSelectionModel().getSelectedItem();
        loadChoices();
        patientBox.getItems().stream().filter(patient -> patient.id() == edited.patientId())
                .forEach(patientBox::setValue);
        patientBox.setDisable(true);
        doctorBox.getItems().stream().filter(doctor -> doctor.id() == edited.doctorId())
                .forEach(doctorBox::setValue);
        datePicker.setValue(edited.start().toLocalDate());
        timeBox.setValue(edited.start().toLocalTime());
        reasonField.setText(edited.reason());
        openForm("Update appointment");
    }

    @FXML
    void save() {
        submit(this::saveAppointment);
    }

    @FXML
    void cancelAppointment() {
        Appointment appointment = table.getSelectionModel().getSelectedItem();
        if (navigator.confirm("Cancel the appointment of " + appointment.patientName() + "?")
                && run(() -> context.appointments().cancel(appointment.id()))) {
            closeForm();
            refresh();
        }
    }

    @Override
    protected void refresh() {
        table.getItems().setAll(context.appointments().findAll());
    }

    private OperationResult<Appointment> saveAppointment() {
        Patient patient = Validator.required("Patient", patientBox.getValue());
        Doctor doctor = Validator.required("Doctor", doctorBox.getValue());
        LocalDateTime start = Validator.required("Date", datePicker.getValue())
                .atTime(Validator.required("Time", timeBox.getValue()));
        String reason = reasonField.getText();
        return edited == null
                ? context.appointments().book(patient.id(), doctor.id(), start, reason)
                : context.appointments().update(edited.id(), doctor.id(), start, reason);
    }

    private void loadChoices() {
        Choices.setItems(patientBox, context.patients().findAll());
        Choices.setItems(doctorBox, context.doctors().findAll());
    }
}
