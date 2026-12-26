# SE430 Hospital Management System

University project for **SE430 Software Testing, Fall 2026**: a JavaFX desktop application with a SQLite
database, 20 functional requirements written in Gherkin, and JUnit 5 tests designed with equivalence
partitioning, 2-value boundary value analysis, statement coverage and branch coverage.

## Requirements to run it

- Windows with a Java JDK, version 21 or newer (`java -version`)
- Nothing else: the Maven Wrapper downloads Maven and all libraries on first use

## Run the application

```powershell
.\mvnw.cmd javafx:run
```

In IntelliJ IDEA, open the folder as a Maven project and run `com.se430.hms.Launcher`.

The database is `database/hospital.db`. If the file does not exist, it is created and filled with fictitious
demonstration data. Demonstration login: `admin@hospital.test` with password `Admin@123`. You can also
create your own account on the login screen.

## Run the tests and measure coverage

```powershell
.\mvnw.cmd clean test
```

The JaCoCo report is written to `coverage/index.html`. The user interface tests open the application window
outside the visible screen area, so they need a normal Windows desktop session.

## Build the PDF

Create `documentation/team.txt` with one line for each team member (`Full name, University ID`), then run:

```powershell
powershell -ExecutionPolicy Bypass -File documentation\build-pdf.ps1
```

The script runs all tests and builds the PDF from their recorded results.
The team file and the PDF contain university IDs, so Git ignores them and they are not in this repository.

## Functional requirements

| # | Requirement | # | Requirement |
|---|---|---|---|
| 1 | User Registration | 11 | View Doctors |
| 2 | User Login | 12 | Search Doctors |
| 3 | User Logout | 13 | Manage Departments |
| 4 | Add Patient | 14 | Book Appointment |
| 5 | Update Patient | 15 | Update Appointment |
| 6 | Delete Patient | 16 | Cancel Appointment |
| 7 | View Patients | 17 | Add Medical Prescription |
| 8 | Search Patients | 18 | View Medical Records |
| 9 | Add Doctor | 19 | Generate Invoice |
| 10 | Update Doctor | 20 | Manage Payments |

## Project structure

```
src/main/java/com/se430/hms/     model, view, controller, service, repository, database, util
src/main/resources/              FXML screens, style sheet, schema.sql
tests/java/                      JUnit 5 tests, one class for each requirement
tests/resources/features/        BDD specifications in Gherkin
database/                        SQLite database with demonstration data
documentation/                   sources of the PDF report
coverage/                        JaCoCo HTML report
screenshots/                     pictures of the application, tests, coverage and database
```

A controller calls a service, a service applies the rules and calls repositories, and a repository runs the
SQL. To add a requirement, add the rule to a service, call it from a controller, and create a test class that
extends `RequirementTest`.
