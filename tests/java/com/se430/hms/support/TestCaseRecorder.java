package com.se430.hms.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * JUnit extension that saves every executed test case to {@code target/test-cases}. The documentation
 * tables are generated from these files, so they always show real results.
 */
public class TestCaseRecorder implements BeforeAllCallback, AfterTestExecutionCallback, AfterAllCallback {

    private static final List<ExecutedCase> RUNNING = new ArrayList<>();
    private static final List<ExecutedCase> FINISHED = new ArrayList<>();

    static void add(ExecutedCase executedCase) {
        RUNNING.add(executedCase);
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        RUNNING.clear();
        FINISHED.clear();
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        boolean passed = context.getExecutionException().isEmpty();
        RUNNING.forEach(executedCase -> FINISHED.add(executedCase.withResult(passed)));
        RUNNING.clear();
    }

    @Override
    public void afterAll(ExtensionContext context) throws IOException {
        Files.createDirectories(ExecutedCase.FOLDER);
        Path file = ExecutedCase.FOLDER.resolve(context.getRequiredTestClass().getSimpleName() + ".tsv");
        Files.write(file, FINISHED.stream().map(ExecutedCase::toLine).toList());
    }
}
