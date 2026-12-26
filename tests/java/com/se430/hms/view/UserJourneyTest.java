package com.se430.hms.view;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.se430.hms.DemoData;
import com.se430.hms.HospitalApp;
import com.se430.hms.model.Appointment;
import com.se430.hms.model.Department;
import com.se430.hms.model.Doctor;
import com.se430.hms.model.Patient;
import com.se430.hms.support.UiDriver;
import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import javafx.scene.control.ButtonType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * Starts the real application on a temporary database and uses all 20 requirements through the screens, in
 * the order of a working day. Run with {@code -Dhms.screenshots=screenshots} to save pictures of each screen.
 */
@Tag("ui")
@DisplayName("User journey through the application window")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserJourneyTest {

    private static final LocalDate VISIT_DAY = LocalDate.now().plusDays(20);

    private UiDriver ui;
    private Path databaseFile;

    @BeforeAll
    void startApplication() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "The journey needs a monitor");
        databaseFile = Files.createTempFile("hospital-journey", ".db");
        System.setProperty("hms.database", databaseFile.toString());
        ui = new UiDriver(new HospitalApp());
        ui.start();
    }

    @AfterAll
    void stopApplication() throws Exception {
        if (ui != null) {
            ui.stop();
            Files.delete(databaseFile);
        }
    }

    private void open(Screen screen) {
        ui.click("menu-" + screen.name());
    }

    private void assertMessage(String expected) {
        assertTrue(ui.isVisible("toast"), "a notification is visible");
        assertEquals(expected, ui.text("toast"));
    }

    private void screenshot(String name) throws Exception {
        String folder = System.getProperty("hms.screenshots");
        if (folder != null) {
            ui.capture(Path.of(folder, name + ".png"));
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. User Registration")
    void registration() throws Exception {
        screenshot("01-login");
        ui.click("registerLink");
        ui.type("nameField", "Alice Smith");
        ui.type("emailField", "alice@uni.edu");
        ui.type("passwordField", "Secure@123");
        ui.type("confirmationField", "Secure@999");
        ui.click("registerButton");
        assertMessage("Passwords do not match");
        screenshot("10-registration-validation");

        ui.type("confirmationField", "Secure@123");
        ui.click("registerButton");
        assertMessage("Registration successful");
        assertTrue(ui.isVisible("loginButton"));
        ui.click("registerLink");
        ui.click("loginLink");
    }

    @Test
    @Order(2)
    @DisplayName("2. User Login")
    void login() {
        ui.type("emailField", "alice@uni.edu");
        ui.type("passwordField", "Wrong@123");
        ui.click("loginButton");
        assertMessage("Invalid email or password");

        ui.type("passwordField", "Secure@123");
        ui.click("loginButton");
        assertMessage("Login successful");
        assertEquals("Alice Smith", ui.text("userName"));
    }

    @Test
    @Order(3)
    @DisplayName("3. User Logout")
    void logout() throws Exception {
        ui.click("logoutButton");
        assertMessage("Logout successful");

        ui.type("emailField", DemoData.ADMIN_EMAIL);
        ui.type("passwordField", DemoData.ADMIN_PASSWORD);
        ui.click("loginButton");
        assertEquals("12", ui.text("patientsLabel"));
        assertEquals("JOD 130.50", ui.text("balanceLabel"));
        screenshot("02-dashboard");
    }

    @Test
    @Order(4)
    @DisplayName("4. Add Patient")
    void addPatient() {
        open(Screen.PATIENTS);
        assertTrue(ui.isDisabled("editButton"), "nothing is selected yet");
        ui.click("addButton");
        ui.type("nameField", "Basma Trial");
        ui.type("nationalIdField", "99000");
        ui.pickDate("birthDatePicker", LocalDate.of(1995, 3, 8));
        ui.choose("genderBox", "Female");
        ui.type("phoneField", "0785550123");
        ui.click("saveButton");
        assertEquals("National ID must be exactly 10 digits", ui.text("formError"));

        ui.type("nationalIdField", "9900000099");
        ui.click("saveButton");
        assertMessage("Patient added successfully");
        assertFalse(ui.isVisible("form"));
    }

    @Test
    @Order(5)
    @DisplayName("5. Update Patient")
    void updatePatient() throws Exception {
        ui.<Patient>selectRow(patient -> patient.fullName().equals("Basma Trial"));
        ui.click("editButton");
        ui.type("addressField", "Aqaba");
        screenshot("03-patients");
        ui.click("saveButton");
        assertMessage("Patient updated successfully");
        assertTrue(ui.column("Address").contains("Aqaba"));
    }

    @Test
    @Order(6)
    @DisplayName("7. View Patients")
    void viewPatients() {
        assertEquals("Page 1 of 2 (13 records)", ui.text("pageLabel"));
        ui.click("nextButton");
        assertEquals("Page 2 of 2 (13 records)", ui.text("pageLabel"));
        assertEquals(3, ui.rowCount());
        ui.click("previousButton");
        assertEquals(10, ui.rowCount());
    }

    @Test
    @Order(7)
    @DisplayName("8. Search Patients")
    void searchPatients() {
        ui.type("searchField", "b");
        ui.click("searchButton");
        assertMessage("Search keyword must be between 2 and 50 characters");
        ui.type("searchField", "9900000099");
        ui.click("searchButton");
        assertEquals("1 match(es)", ui.text("pageLabel"));
        assertEquals("Basma Trial\n", ui.column("Full name"));
    }

    @Test
    @Order(8)
    @DisplayName("6. Delete Patient")
    void deletePatient() {
        ui.<Patient>selectRow(patient -> patient.fullName().equals("Basma Trial"));
        ui.clickAndAnswer("deleteButton", ButtonType.NO);
        assertEquals(1, ui.rowCount(), "answering No keeps the patient");
        ui.clickAndAnswer("deleteButton", ButtonType.YES);
        assertMessage("Patient deleted successfully");

        ui.click("clearButton");
        assertEquals("Page 1 of 2 (12 records)", ui.text("pageLabel"));
        ui.<Patient>selectRow(patient -> patient.fullName().equals("Ahmad Sample"));
        ui.clickAndAnswer("deleteButton", ButtonType.YES);
        assertMessage("Patient has appointments and cannot be deleted");
    }

    @Test
    @Order(9)
    @DisplayName("9. Add Doctor")
    void addDoctor() {
        open(Screen.DOCTORS);
        ui.click("addButton");
        ui.type("nameField", "Yusuf Trial");
        ui.type("emailField", "yusuf.trial@hospital.test");
        ui.type("phoneField", "0790000199");
        ui.choose("departmentBox", "Radiology");
        ui.type("specializationField", "Ultrasound");
        ui.type("feeField", "forty");
        ui.click("saveButton");
        assertEquals("Consultation fee must be a number", ui.text("formError"));

        ui.type("feeField", "40");
        ui.click("saveButton");
        assertMessage("Doctor added successfully");
    }

    @Test
    @Order(10)
    @DisplayName("10. Update Doctor")
    void updateDoctor() throws Exception {
        ui.<Doctor>selectRow(doctor -> doctor.fullName().equals("Yusuf Trial"));
        ui.click("editButton");
        ui.type("feeField", "42.50");
        screenshot("04-doctors");
        ui.click("saveButton");
        assertMessage("Doctor updated successfully");
        assertTrue(ui.column("Fee").contains("42.50"));
    }

    @Test
    @Order(11)
    @DisplayName("11. View Doctors")
    void viewDoctors() {
        assertEquals("Page 1 of 1 (6 records)", ui.text("pageLabel"));
        assertEquals(6, ui.rowCount());
        assertTrue(ui.isDisabled("nextButton"));
    }

    @Test
    @Order(12)
    @DisplayName("12. Search Doctors")
    void searchDoctors() {
        ui.type("searchField", "cardiology");
        ui.click("searchButton");
        assertEquals("Lina Haddad\nRana Aziz\n", ui.column("Full name"));
    }

    @Test
    @Order(13)
    @DisplayName("13. Manage Departments")
    void manageDepartments() throws Exception {
        open(Screen.DEPARTMENTS);
        ui.click("addButton");
        ui.type("nameField", "Dermatology");
        ui.type("descriptionField", "Skin care");
        ui.click("saveButton");
        assertMessage("Department added successfully");

        ui.<Department>selectRow(department -> department.name().equals("Dermatology"));
        ui.click("editButton");
        ui.type("descriptionField", "Skin, hair and nail care");
        screenshot("11-departments");
        ui.click("saveButton");
        assertMessage("Department updated successfully");

        ui.<Department>selectRow(department -> department.name().equals("Dermatology"));
        ui.clickAndAnswer("deleteButton", ButtonType.NO);
        ui.clickAndAnswer("deleteButton", ButtonType.YES);
        assertMessage("Department deleted successfully");
        ui.<Department>selectRow(department -> department.name().equals("Cardiology"));
        ui.clickAndAnswer("deleteButton", ButtonType.YES);
        assertMessage("Department has doctors and cannot be deleted");
    }

    @Test
    @Order(14)
    @DisplayName("14. Book Appointment")
    void bookAppointment() {
        open(Screen.APPOINTMENTS);
        ui.click("addButton");
        ui.click("saveButton");
        assertEquals("Patient is required", ui.text("formError"));

        ui.choose("patientBox", "Dana Example");
        ui.choose("doctorBox", "Omar Nasser");
        ui.pickDate("datePicker", VISIT_DAY);
        ui.choose("timeBox", "11:00");
        ui.type("reasonField", "Allergy test");
        ui.click("saveButton");
        assertMessage("Appointment booked successfully");
    }

    @Test
    @Order(15)
    @DisplayName("15. Update Appointment")
    void updateAppointment() throws Exception {
        ui.<Appointment>selectRow(appointment -> appointment.reason().equals("Allergy test"));
        ui.click("editButton");
        ui.choose("timeBox", "12:30");
        screenshot("05-appointments");
        ui.click("saveButton");
        assertMessage("Appointment updated successfully");
        assertTrue(ui.column("Date and time").contains("12:30"));
    }

    @Test
    @Order(16)
    @DisplayName("16. Cancel Appointment")
    void cancelAppointment() {
        ui.<Appointment>selectRow(appointment -> appointment.reason().equals("Shoulder pain"));
        ui.clickAndAnswer("cancelButton", ButtonType.NO);
        ui.clickAndAnswer("cancelButton", ButtonType.YES);
        assertMessage("Appointment cancelled successfully");

        ui.<Appointment>selectRow(appointment -> appointment.reason().equals("Shoulder pain"));
        ui.clickAndAnswer("cancelButton", ButtonType.YES);
        assertMessage("Only scheduled appointments can be cancelled");
    }

    @Test
    @Order(17)
    @DisplayName("17. Add Medical Prescription")
    void addPrescription() throws Exception {
        open(Screen.PRESCRIPTIONS);
        ui.click("addButton");
        ui.choose("appointmentBox", "Dana Example");
        ui.type("diagnosisField", "Seasonal allergy");
        ui.type("medicationField", "Loratadine");
        ui.type("dosageField", "10 mg once daily");
        ui.type("durationField", "91");
        ui.click("saveButton");
        assertEquals("Duration in days must be between 1 and 90", ui.text("formError"));
        screenshot("07-prescriptions");

        ui.type("durationField", "14");
        ui.click("saveButton");
        assertMessage("Prescription added successfully");
        assertTrue(ui.column("Medication").contains("Loratadine"));
    }

    @Test
    @Order(18)
    @DisplayName("18. View Medical Records")
    void viewMedicalRecords() throws Exception {
        open(Screen.MEDICAL_RECORDS);
        ui.choose("patientBox", "Yara Demo");
        assertEquals("1 visit(s) found", ui.text("resultLabel"));
        ui.choose("patientBox", "Zaid Prototype");
        assertEquals("No medical records found", ui.text("resultLabel"));
        ui.choose("patientBox", "Ahmad Sample");
        assertEquals("2 visit(s) found", ui.text("resultLabel"));
        assertTrue(ui.text("patientDetails").contains("A+"));
        screenshot("06-medical-records");
    }

    @Test
    @Order(19)
    @DisplayName("19. Generate Invoice")
    void generateInvoice() throws Exception {
        open(Screen.BILLING);
        ui.click("addButton");
        ui.choose("appointmentBox", "Dana Example");
        ui.type("chargesField", "15");
        ui.type("discountField", "25");
        screenshot("08-billing");
        ui.click("saveButton");
        assertMessage("Invoice generated. Total: 30.00");
        assertTrue(ui.column("Total").contains("30.00"));
    }

    @Test
    @Order(20)
    @DisplayName("20. Manage Payments")
    void managePayments() throws Exception {
        open(Screen.PAYMENTS);
        ui.click("addButton");
        ui.choose("invoiceBox", "Dana Example");
        ui.type("amountField", "31");
        ui.choose("methodBox", "Card");
        ui.click("saveButton");
        assertEquals("Payment amount must be between 0.01 and 30.00", ui.text("formError"));

        ui.type("amountField", "30");
        ui.click("saveButton");
        assertMessage("Payment recorded. Invoice is fully paid");
        screenshot("09-payments");
        ui.choose("filterBox", "Dana Example");
        assertAll("payments of one invoice",
                () -> assertEquals(1, ui.rowCount()),
                () -> assertEquals("JOD 30.00\n", ui.column("Amount")));
        ui.click("showAllButton");
        assertEquals(3, ui.rowCount());
        ui.click("logoutButton");
        assertMessage("Logout successful");
    }
}
