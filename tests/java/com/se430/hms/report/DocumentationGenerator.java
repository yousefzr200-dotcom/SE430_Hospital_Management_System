package com.se430.hms.report;

import com.se430.hms.support.ExecutedCase;
import com.se430.hms.support.Technique;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

/**
 * Writes the project documentation from the results of the last test run. It invents nothing: test outputs
 * come from {@link ExecutedCase#FOLDER}, test totals from Surefire and percentages from JaCoCo.
 */
public final class DocumentationGenerator {

    private static final Path OUTPUT = Path.of("target", "documentation.html");
    private static final Path TEAM_FILE = Path.of("documentation", "team.txt");
    private static final Pattern MESSAGE = Pattern.compile("message \"([^\"]+)\"");

    /** The functions that implement each requirement, in requirement order. */
    private static final List<List<String>> FUNCTIONS = List.of(
            List.of("AuthService.register", "Validator.personName", "Validator.email", "Validator.password",
                    "Validator.requiredText", "Validator.text"),
            List.of("AuthService.login", "AuthService.rejectWrongPassword", "User.isLockedAt",
                    "PasswordHasher.matches"),
            List.of("AuthService.logout"),
            List.of("PatientService.add", "PatientService.validate", "Validator.nationalId",
                    "Validator.dateOfBirth", "Validator.phone", "Validator.required", "Validator.optionalText"),
            List.of("PatientService.update", "PatientService.requirePatient", "PatientService.validate"),
            List.of("PatientService.delete", "PatientService.requirePatient"),
            List.of("PatientService.viewPage", "Page.load"),
            List.of("PatientService.search", "Validator.keyword", "Validator.text"),
            List.of("DoctorService.add", "DoctorService.validate", "DoctorService.requireDepartment",
                    "Validator.amount", "NumberParser.decimal"),
            List.of("DoctorService.update", "DoctorService.validate"),
            List.of("DoctorService.viewPage", "Page.load"),
            List.of("DoctorService.search", "Validator.keyword", "Validator.text"),
            List.of("DepartmentService.add", "DepartmentService.update", "DepartmentService.delete",
                    "DepartmentService.validate", "DepartmentService.requireDepartment"),
            List.of("AppointmentService.book", "AppointmentService.validateDetails",
                    "AppointmentService.validateStart", "AppointmentService.requireFreeSlot"),
            List.of("AppointmentService.update", "AppointmentService.requireAppointment",
                    "AppointmentService.requireScheduled", "AppointmentService.validateDetails"),
            List.of("AppointmentService.cancel", "AppointmentService.requireAppointment",
                    "AppointmentService.requireScheduled"),
            List.of("PrescriptionService.add", "Validator.range", "NumberParser.integer"),
            List.of("MedicalRecordService.view"),
            List.of("InvoiceService.generate", "InvoiceService.calculateTotal"),
            List.of("PaymentService.record", "PaymentService.findByInvoice", "PaymentService.requireInvoice",
                    "Invoice.status"));

    private final StringBuilder html = new StringBuilder();
    private final List<ExecutedCase> cases;
    private final List<List<String>> features;
    private final CoverageReport coverage;

    private DocumentationGenerator() throws Exception {
        cases = readCases();
        features = readFeatures();
        coverage = new CoverageReport(Path.of("coverage", "jacoco.xml"));
    }

    public static void main(String[] args) throws Exception {
        DocumentationGenerator generator = new DocumentationGenerator();
        generator.verifyConsistency();
        generator.write();
        System.out.println("Written " + OUTPUT + " with " + generator.cases.size() + " executed test cases");
    }

    // ---- input ----

    private static List<ExecutedCase> readCases() throws IOException {
        List<ExecutedCase> result = new ArrayList<>();
        for (Path file : list(ExecutedCase.FOLDER)) {
            Files.readAllLines(file).stream().map(ExecutedCase::fromLine).forEach(result::add);
        }
        result.sort(Comparator.comparing(ExecutedCase::id));
        return result;
    }

    private static List<List<String>> readFeatures() throws IOException {
        List<List<String>> result = new ArrayList<>();
        for (Path file : list(Path.of("tests", "resources", "features"))) {
            result.add(Files.readAllLines(file));
        }
        return result;
    }

    private static List<Path> list(Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            return files.sorted().toList();
        }
    }

    /** Stops when a requirement is incomplete or a scenario promises a message that no test observed. */
    private void verifyConsistency() {
        if (features.size() != FUNCTIONS.size()) {
            throw new IllegalStateException("Expected 20 feature files but found " + features.size());
        }
        long differentIds = cases.stream().map(ExecutedCase::id).distinct().count();
        if (differentIds != cases.size()) {
            throw new IllegalStateException("Test case IDs are not unique");
        }
        for (int number = 1; number <= FUNCTIONS.size(); number++) {
            for (Technique technique : Technique.values()) {
                if (casesOf(number, technique).isEmpty()) {
                    throw new IllegalStateException("Requirement " + number + " has no " + technique);
                }
            }
            List<String> outputs = cases.stream().filter(ofRequirement(number)).map(ExecutedCase::actual).toList();
            Matcher messages = MESSAGE.matcher(String.join("\n", features.get(number - 1)));
            while (messages.find()) {
                if (!outputs.contains(messages.group(1))) {
                    throw new IllegalStateException(
                            "Requirement " + number + " never produced the message: " + messages.group(1));
                }
            }
        }
    }

    private static Predicate<ExecutedCase> ofRequirement(int number) {
        return executedCase -> executedCase.requirement() == number;
    }

    private List<ExecutedCase> casesOf(int number, Technique technique) {
        return cases.stream().filter(ofRequirement(number))
                .filter(executedCase -> executedCase.technique() == technique).toList();
    }

    private String nameOf(int number) {
        return features.get(number - 1).getFirst().replace("Feature:", "").strip();
    }

    // ---- output ----

    private void write() throws Exception {
        html.append("<!DOCTYPE html><html lang='en'><head><meta charset='utf-8'>")
                .append("<title>SE430 Hospital Management System</title><style>")
                .append(Files.readString(Path.of("documentation", "document.css")))
                .append("</style></head><body>");
        writeCover();
        writeContents();
        html.append(Files.readString(Path.of("documentation", "overview.html")));
        writeTestingSummary();
        html.append("<h1 id='requirements'>3. Requirements and test cases</h1>")
                .append(Files.readString(Path.of("documentation", "techniques.html")));
        for (int number = 1; number <= FUNCTIONS.size(); number++) {
            writeRequirement(number);
        }
        writeScreenshots();
        html.append("</body></html>");
        Files.writeString(OUTPUT, html);
    }

    private void writeCover() throws IOException {
        html.append("""
                <section class='cover'>
                <p class='course'>SE430 Software Testing, Fall 2026</p>
                <p class='title'>Hospital Management System</p>
                <p class='subtitle'>Requirements in BDD format, black-box and white-box test cases,
                and code coverage report</p>
                <table class='team'><tr><th>Team member</th><th>University ID</th></tr>
                """);
        List<String> members = Files.exists(TEAM_FILE)
                ? Files.readAllLines(TEAM_FILE).stream().filter(line -> !line.isBlank() && !line.startsWith("#")).toList()
                : List.of();
        for (int i = 0; i < (members.isEmpty() ? 4 : members.size()); i++) {
            String[] parts = i < members.size() ? members.get(i).split(",", 2) : new String[] {"", ""};
            row("td", parts[0].strip(), parts.length > 1 ? parts[1].strip() : "");
        }
        html.append("</table></section>");
    }

    private void writeContents() {
        html.append("<section class='page'><h1>Contents</h1><ul class='contents'>")
                .append("<li><a href='#overview'>1. Project overview</a></li>")
                .append("<li><a href='#summary'>2. Testing summary and code coverage</a></li>")
                .append("<li><a href='#requirements'>3. Requirements and test cases</a><ul>");
        for (int number = 1; number <= FUNCTIONS.size(); number++) {
            html.append("<li><a href='#r%d'>Requirement #%d: %s</a></li>".formatted(number, number, nameOf(number)));
        }
        html.append("</ul></li><li><a href='#screens'>4. Screenshots</a></li></ul></section>");
    }

    private void writeTestingSummary() throws Exception {
        long passed = cases.stream().filter(ExecutedCase::passed).count();
        int[] junit = readJUnitTotals();
        html.append("<h1 id='summary'>2. Testing summary and code coverage</h1><h2>2.1 Results</h2><table>");
        row("th", "Measure", "Executed", "Passed", "Failed", "Skipped");
        row("td", "JUnit 5 tests", junit[0], junit[0] - junit[1] - junit[2], junit[1], junit[2]);
        row("td", "Documented test cases (tables 1 to 4)", cases.size(), passed, cases.size() - passed, 0);
        html.append("</table><p>One JUnit test may run several documented cases, and the JUnit total also contains ")
                .append("database, utility and user interface tests that belong to no single table.</p>")
                .append("<h2>2.2 Documented test cases per requirement</h2><table class='numbers'>");
        row("th", "#", "Requirement", "EP", "2-BVA", "Statement", "Branch", "Total", "Passed");
        for (int number = 1; number <= FUNCTIONS.size(); number++) {
            int current = number;
            List<Integer> counts = Stream.of(Technique.values()).map(t -> casesOf(current, t).size()).toList();
            row("td", number, nameOf(number), counts.get(0), counts.get(1), counts.get(2), counts.get(3),
                    counts.stream().mapToInt(Integer::intValue).sum(),
                    cases.stream().filter(ofRequirement(number)).filter(ExecutedCase::passed).count());
        }
        html.append("</table><h2>2.3 Code coverage measured by JaCoCo</h2><table class='numbers'>");
        row("th", "Package", "Line", "Instruction", "Branch", "Method");
        for (String name : coverage.packages()) {
            row("td", name.replace('/', '.'), coverage.ofPackage(name, "LINE"),
                    coverage.ofPackage(name, "INSTRUCTION"), coverage.ofPackage(name, "BRANCH"),
                    coverage.ofPackage(name, "METHOD"));
        }
        row("th", "Whole project", coverage.total("LINE"), coverage.total("INSTRUCTION"),
                coverage.total("BRANCH"), coverage.total("METHOD"));
        html.append("</table>").append(Files.readString(Path.of("documentation", "coverage-notes.html")));
    }

    /** Returns the executed, failed (including errors) and skipped JUnit tests. */
    private static int[] readJUnitTotals() throws Exception {
        int[] totals = new int[3];
        for (Path file : list(Path.of("target", "surefire-reports"))) {
            if (file.getFileName().toString().matches("TEST-.*\\.xml")) {
                Element suite = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                        .parse(file.toFile()).getDocumentElement();
                totals[0] += number(suite, "tests");
                totals[1] += number(suite, "failures") + number(suite, "errors");
                totals[2] += number(suite, "skipped");
            }
        }
        return totals;
    }

    private static int number(Element element, String attribute) {
        return Integer.parseInt(element.getAttribute(attribute));
    }

    private void writeRequirement(int number) {
        html.append("<section class='requirement'><h2 id='r%d'>Requirement #%d: %s</h2>"
                .formatted(number, number, nameOf(number)));
        writeFeature(features.get(number - 1));
        writeTable(number, 1, "Equivalent partition test cases", Technique.EQUIVALENCE_PARTITIONING, false);
        writeTable(number, 2, "2-BVA test cases", Technique.BOUNDARY_VALUE_ANALYSIS, false);

        html.append("<h3>Functions under white-box test</h3><table class='numbers'>");
        row("th", "Function", "Line coverage", "Branch coverage");
        for (String function : FUNCTIONS.get(number - 1)) {
            row("td", function + "()", coverage.ofFunction(function, "LINE"),
                    coverage.ofFunction(function, "BRANCH"));
        }
        html.append("</table>");
        writeTable(number, 3, "Statement coverage test cases", Technique.STATEMENT_COVERAGE, true);
        writeTable(number, 4, "Branch coverage test cases", Technique.BRANCH_COVERAGE, true);
        html.append("</section>");
    }

    private void writeFeature(List<String> lines) {
        String text = lines.stream().map(DocumentationGenerator::escape)
                .map(line -> line.replaceFirst(
                        "^(\\s*)(Feature:|Background:|Scenario:|Given|When|Then|And)", "$1<b>$2</b>"))
                .collect(Collectors.joining("\n"));
        html.append("<h3>BDD description</h3><pre>").append(text).append("</pre>");
    }

    private void writeTable(int number, int table, String title, Technique technique, boolean withResult) {
        List<ExecutedCase> rows = casesOf(number, technique);
        html.append("<h3>Table %d-%d: %s</h3><table class='cases%s'>"
                .formatted(number, table, title, withResult ? " with-result" : ""));
        html.append("<thead>");
        if (withResult) {
            row("th", "Test Case ID", "Input condition", "Input", "Actual output", "Expected output", "Pass/Fail");
        } else {
            row("th", "Test Case ID", "Input condition", "Input", "Actual output", "Expected output");
        }
        html.append("</thead><tbody>");
        for (ExecutedCase row : rows) {
            if (withResult) {
                row("td", row.id(), row.condition(), row.input(), row.actual(), row.expected(), result(row));
            } else {
                row("td", row.id(), row.condition(), row.input(), row.actual(), row.expected());
            }
        }
        long passed = rows.stream().filter(ExecutedCase::passed).count();
        html.append("</tbody></table><p class='result'>Result: %d of %d passed.</p>"
                .formatted(passed, rows.size()));
    }

    private static String result(ExecutedCase executedCase) {
        return executedCase.passed() ? "Pass" : "Fail";
    }

    private void writeScreenshots() throws IOException {
        html.append("<h1 id='screens'>4. Screenshots</h1>");
        for (Path file : list(Path.of("screenshots"))) {
            String name = file.getFileName().toString();
            if (name.endsWith(".png")) {
                String caption = name.replaceFirst("^\\d+-", "").replace(".png", "").replace('-', ' ')
                        .replace("junit", "JUnit").replace("jacoco", "JaCoCo");
                html.append("<figure><img src='%s' alt=''><figcaption>%s</figcaption></figure>".formatted(
                        file.toUri(), Character.toUpperCase(caption.charAt(0)) + caption.substring(1)));
            }
        }
    }

    private void row(String cellTag, Object... values) {
        html.append("<tr>");
        for (Object value : values) {
            html.append('<').append(cellTag).append('>').append(escape(String.valueOf(value)))
                    .append("</").append(cellTag).append('>');
        }
        html.append("</tr>");
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
