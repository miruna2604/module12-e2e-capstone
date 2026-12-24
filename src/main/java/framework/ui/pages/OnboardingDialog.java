package framework.ui.pages;

import com.microsoft.playwright.Page;

/** The dialog shown to a user without a bank account right after the first sign-in. */
public class OnboardingDialog {

    private final Page page;

    public OnboardingDialog(Page page) {
        this.page = page;
    }

    public void createBankAccount(String bankName, String routingNumber, String accountNumber) {
        page.locator("[data-test='user-onboarding-next']").click();
        page.locator("[data-test='bankaccount-bankName-input'] input").fill(bankName);
        page.locator("[data-test='bankaccount-routingNumber-input'] input").fill(routingNumber);
        page.locator("[data-test='bankaccount-accountNumber-input'] input").fill(accountNumber);
        page.locator("[data-test='bankaccount-submit']").click();
    }
}
