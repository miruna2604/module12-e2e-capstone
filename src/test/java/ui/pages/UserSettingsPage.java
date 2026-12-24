package ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class UserSettingsPage {

    private Locator settingsForm;
    private Locator firstNameInput;
    private Locator phoneNumberInput;
    private Locator saveButton;

    public void init(Page page) {
        settingsForm = page.locator("[data-test='user-settings-form']");
        firstNameInput = page.locator("[data-test='user-settings-firstName-input']");
        phoneNumberInput = page.locator("[data-test='user-settings-phoneNumber-input']");
        saveButton = page.locator("[data-test='user-settings-submit']");
    }

    public void waitUntilVisible() {
        settingsForm.waitFor();
    }

    public void updateFirstNameAndPhoneNumber(String firstName, String phoneNumber) {
        firstNameInput.fill(firstName);
        phoneNumberInput.fill(phoneNumber);
    }

    public void save() {
        saveButton.click();
    }
}
