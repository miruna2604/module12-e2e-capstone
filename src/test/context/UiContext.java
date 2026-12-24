package context;

import com.microsoft.playwright.Page;
import framework.ui.pages.HomePage;
import framework.ui.support.UiSession;

/** The browser of the running scenario. It starts on first use and is closed by the scenario hooks. */
public class UiContext {

    private UiSession session;
    private HomePage homePage;

    public Page page() {
        return session().page();
    }

    public UiSession session() {
        if (session == null) {
            session = new UiSession();
        }
        return session;
    }

    public boolean isStarted() {
        return session != null;
    }

    public HomePage homePage() {
        return homePage;
    }

    public void homePage(HomePage homePage) {
        this.homePage = homePage;
    }

    public void close() {
        if (session != null) {
            session.close();
            session = null;
        }
    }
}
