package framework.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import framework.config.AppUrls;

public class UserSettingsPage {

    private final Page page;
    private final Locator firstNameInput;
    private final Locator lastNameInput;
    private final Locator emailInput;
    private final Locator phoneNumberInput;
    private final Locator submitButton;

    public UserSettingsPage(Page page) {
        this.page = page;
        firstNameInput = page.locator("[data-test='user-settings-firstName-input']");
        lastNameInput = page.locator("[data-test='user-settings-lastName-input']");
        emailInput = page.locator("[data-test='user-settings-email-input']");
        phoneNumberInput = page.locator("[data-test='user-settings-phoneNumber-input']");
        submitButton = page.locator("[data-test='user-settings-submit']");
    }

    public UserSettingsPage open() {
        page.navigate(AppUrls.app() + "/user/settings");
        return this;
    }

    public void updateProfile(String firstName, String lastName, String email, String phoneNumber) {
        firstNameInput.fill(firstName);
        lastNameInput.fill(lastName);
        emailInput.fill(email);
        phoneNumberInput.fill(phoneNumber);
        submitButton.click();
    }

    public int updateFirstName(String userId, String firstName) {
        Response response = page.waitForResponse(
                candidate -> candidate.url().endsWith("/users/" + userId)
                        && "PATCH".equals(candidate.request().method()),
                () -> {
                    firstNameInput.fill(firstName);
                    submitButton.click();
                });
        return response.status();
    }

    public String firstName() {
        return firstNameInput.inputValue();
    }
}