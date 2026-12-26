package com.se430.hms.controller;

import com.se430.hms.model.Appointment;
import com.se430.hms.model.DashboardSummary;
import com.se430.hms.view.Formats;
import com.se430.hms.view.Navigator;
import com.se430.hms.view.Tables;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class DashboardController extends ScreenController {

    @FXML private Label patientsLabel;
    @FXML private Label doctorsLabel;
    @FXML private Label todayLabel;
    @FXML private Label balanceLabel;
    @FXML private TableView<Appointment> table;

    public DashboardController(Navigator navigator) {
        super(navigator);
    }

    @FXML
    void initialize() {
        Tables.addColumn(table, "Date and time", 170, a -> Formats.dateTime(a.start()));
        Tables.addColumn(table, "Patient", 190, Appointment::patientName);
        Tables.addColumn(table, "Doctor", 190, Appointment::doctorName);
        Tables.addColumn(table, "Reason", 260, Appointment::reason);

        DashboardSummary summary = context.dashboard().summary();
        patientsLabel.setText(String.valueOf(summary.patients()));
        doctorsLabel.setText(String.valueOf(summary.doctors()));
        todayLabel.setText(String.valueOf(summary.appointmentsToday()));
        balanceLabel.setText(Formats.money(summary.outstandingBalance()));
        table.getItems().setAll(summary.upcomingAppointments());
    }
}
