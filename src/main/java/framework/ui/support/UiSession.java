package framework.ui.support;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import framework.browser.BrowserManager;
import framework.config.ConfigManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** One browser, context and page with tracing, living for the duration of a scenario. */
public class UiSession implements AutoCloseable {

    private static final Path ARTIFACTS_DIRECTORY = Path.of("target", "test-artifacts");

    private final BrowserManager browserManager = new BrowserManager();
    private BrowserContext context;
    private Page page;

    public UiSession() {
        openContext();
    }

    public Page page() {
        return page;
    }

    public BrowserContext context() {
        return context;
    }

    /** Replaces the browser context so the next login starts without the previous user's session. */
    public void startNewContext() {
        closeContext();
        openContext();
    }

    public byte[] screenshot() {
        return page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
    }

    /** Saves the Playwright trace of the current context, to be opened with the Playwright trace viewer. */
    public Path saveTrace(String name) throws IOException {
        Files.createDirectories(ARTIFACTS_DIRECTORY);
        Path trace = ARTIFACTS_DIRECTORY.resolve(name.replaceAll("[^a-zA-Z0-9-_]", "_") + "-trace.zip");
        context.tracing().stop(new Tracing.StopOptions().setPath(trace));
        return trace;
    }

    @Override
    public void close() {
        try {
            closeContext();
        } finally {
            browserManager.close();
        }
    }

    private void openContext() {
        context = browserManager.createContext();
        page = context.newPage();
        page.setDefaultTimeout(ConfigManager.getInt("timeout.default"));
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));
    }

    private void closeContext() {
        if (context != null) {
            context.close();
            context = null;
        }
    }
}
