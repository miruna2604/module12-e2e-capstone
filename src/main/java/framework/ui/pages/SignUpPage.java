package framework.ui.pages;

import com.microsoft.playwright.Page;
import framework.config.AppUrls;

public class SignUpPage {

    private final Page page;

    public SignUpPage(Page page) {
        this.page = page;
    }

    public void signUp(String firstName, String lastName, String username, String password) {
        open();
        enterDetails(firstName, lastName, username, password);
        confirmPassword(password);
        page.locator("[data-test='signup-submit']").click();
    }

    public void open() {
        page.navigate(AppUrls.app() + "/signup");
    }

    public void enterDetails(String firstName, String lastName, String username, String password) {
        page.locator("#firstName").fill(firstName);
        page.locator("#lastName").fill(lastName);
        page.locator("#username").fill(username);
        page.locator("#password").fill(password);
    }

    public void confirmPassword(String password) {
        page.locator("#confirmPassword").fill(password);
    }

    public boolean isPasswordMismatchMessageVisible() {
        var message = page.getByText("Password does not match");
        message.waitFor();
        return message.isVisible();
    }

    public boolean isSignupButtonDisabled() {
        return page.locator("[data-test='signup-submit']").isDisabled();
    }

}
