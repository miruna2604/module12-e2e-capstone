package framework.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import framework.config.AppUrls;

public class LoginPage {

    private static final String SIGN_IN_ROUTE = "/signin";

    private final Page page;
    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator signInButton;
    private final Locator errorMessage;

    public LoginPage(Page page) {
        this.page = page;
        usernameInput = page.locator("#username");
        passwordInput = page.getByLabel("Password");
        signInButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In"));
        errorMessage = page.locator("[data-test='signin-error']");
    }

    public LoginPage open() {
        page.navigate(AppUrls.app() + SIGN_IN_ROUTE);
        return this;
    }

    /** Submits the sign-in form without waiting for a page, for users who land on the onboarding dialog. */
    public void submitCredentials(String username, String password) {
        usernameInput.fill(username);
        passwordInput.fill(password);
        signInButton.click();
    }

    public void waitForErrorMessage() {
        errorMessage.waitFor();
    }

    public String getErrorMessageText() {
        return errorMessage.innerText();
    }

    public HomePage login(String username, String password) {
        submitCredentials(username, password);
        HomePage homePage = new HomePage(page);
        homePage.waitUntilLoaded();
        return homePage;
    }
}
