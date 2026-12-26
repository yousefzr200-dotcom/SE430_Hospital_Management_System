package com.se430.hms.support;

import java.nio.file.Path;
import java.util.List;

/** One documented test case with the output that was really observed when it ran. */
public record ExecutedCase(int requirement, Technique technique, String id, String condition, String input,
                           String actual, String expected, boolean passed) {

    public static final Path FOLDER = Path.of("target", "test-cases");
    private static final String SEPARATOR = "\t";

    ExecutedCase withResult(boolean testPassed) {
        return new ExecutedCase(requirement, technique, id, condition, input, actual, expected, testPassed);
    }

    String toLine() {
        return String.join(SEPARATOR, List.of(String.valueOf(requirement), technique.name(), id, condition,
                input, actual, expected, String.valueOf(passed)));
    }

    public static ExecutedCase fromLine(String line) {
        String[] parts = line.split(SEPARATOR, -1);
        return new ExecutedCase(Integer.parseInt(parts[0]), Technique.valueOf(parts[1]), parts[2], parts[3],
                parts[4], parts[5], parts[6], Boolean.parseBoolean(parts[7]));
    }
}
