package hooks;

import context.ApiContext;
import context.DatabaseContext;
import context.UiContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.opentest4j.TestAbortedException;

import java.io.IOException;

/** Skips ignored scenarios and releases the browser, API clients and database connections after every scenario. */
public class ScenarioHooks {

    private static final String IGNORE_TAG = "@ignore";

    private final UiContext ui;
    private final ApiContext api;
    private final DatabaseContext database;

    public ScenarioHooks(UiContext ui, ApiContext api, DatabaseContext database) {
        this.ui = ui;
        this.api = api;
        this.database = database;
    }

    /** Reports a scenario tagged @ignore as skipped, so it stays visible in the report. */
    @Before(order = 0)
    public void skipIgnoredScenario(Scenario scenario) {
        if (scenario.getSourceTagNames().contains(IGNORE_TAG)) {
            throw new TestAbortedException("Scenario is tagged " + IGNORE_TAG);
        }
    }

    @After
    public void releaseResources(Scenario scenario) {
        try {
            if (scenario.isFailed() && ui.isStarted()) {
                attachFailureEvidence(scenario);
            }
        } finally {
            ui.close();
            api.close();
            database.close();
        }
    }

    private void attachFailureEvidence(Scenario scenario) {
        try {
            scenario.attach(ui.session().screenshot(), "image/png", "Screenshot at failure");
            ui.session().saveTrace(scenario.getName());
        } catch (RuntimeException | IOException e) {
            System.err.println("Could not save the failure evidence: " + e.getMessage());
        }
    }
}
