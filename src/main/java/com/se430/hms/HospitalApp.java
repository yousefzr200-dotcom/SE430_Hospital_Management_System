package com.se430.hms;

import com.se430.hms.database.Database;
import com.se430.hms.view.Dialogs;
import com.se430.hms.view.Navigator;
import java.nio.file.Path;
import java.time.Clock;
import javafx.application.Application;
import javafx.stage.Stage;

public class HospitalApp extends Application {

    /** Overridable with {@code -Dhms.database=...}; relative to the folder the application starts in. */
    private static final String DATABASE_FILE = System.getProperty("hms.database", "database/hospital.db");

    private ApplicationContext context;

    @Override
    public void start(Stage stage) {
        context = new ApplicationContext(Database.open(Path.of(DATABASE_FILE)), Clock.systemDefaultZone());
        DemoData.loadIfEmpty(context);
        new Navigator(stage, context, Dialogs::confirm).start();
    }

    @Override
    public void stop() {
        if (context != null) {
            context.close();
        }
    }
}
