package framework.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import framework.config.AppUrls;

public class NewTransactionPage {

    private final Page page;
    private final Locator confirmation;
    private final Locator createAnotherTransaction;

    public NewTransactionPage(Page page) {
        this.page = page;
        confirmation = page.locator("[data-test='new-transaction-return-to-transactions']");
        createAnotherTransaction = page.locator("[data-test='new-transaction-create-another-transaction']");
    }

    public NewTransactionPage open() {
        page.navigate(AppUrls.app() + "/transaction/new");
        return this;
    }

    public void pay(String otherUserSearchText, String otherUserId, String amount, String description) {
        submit(otherUserSearchText, otherUserId, amount, description, "submit-payment");
    }

    public void request(String otherUserSearchText, String otherUserId, String amount, String description) {
        submit(otherUserSearchText, otherUserId, amount, description, "submit-request");
    }

    public boolean isConfirmationVisible() {
        return confirmation.isVisible();
    }

    public boolean isOnNewTransactionPage() {
        return page.url().equals(AppUrls.app() + "/transaction/new");
    }

    public boolean isPaymentCompletionMessageVisible(String description) {
        Locator message = page.getByRole(AriaRole.HEADING)
                .filter(new Locator.FilterOptions().setHasText("Paid "))
                .filter(new Locator.FilterOptions().setHasText(description));
        return message.isVisible();
    }

    public boolean isCreateAnotherTransactionVisible() {
        return createAnotherTransaction.isVisible();
    }

    public NewTransactionPage selectFirstRecipient() {
        Locator firstRecipient = page.locator("[data-test^='user-list-item-']").first();
        firstRecipient.waitFor();
        firstRecipient.click();
        page.locator("[data-test='transaction-create-form']").waitFor();
        return this;
    }

    public void typeAndPressTab(String text) {
        page.keyboard().type(text);
        page.keyboard().press("Tab");
    }

    public void pressEnter() {
        page.keyboard().press("Enter");
    }

    public String activeControlTestId() {
        return (String) page.evaluate("() => {"
                + "const active = document.activeElement;"
                + "return active?.getAttribute('data-test')"
                + " || active?.closest('[data-test]')?.getAttribute('data-test')"
                + " || '';"
                + "}");
    }

    public long accessibleLabelCount(String label) {
        return page.getByLabel(label).count();
    }

    public void waitForConfirmation() {
        confirmation.waitFor();
    }

    private void submit(String otherUserSearchText, String otherUserId, String amount, String description,
            String submitButton) {
        page.locator("[data-test='user-list-search-input']").fill(otherUserSearchText);
        page.locator("[data-test='user-list-item-" + otherUserId + "']").click();
        page.locator("[data-test='transaction-create-amount-input'] input").fill(amount);
        page.locator("[data-test='transaction-create-description-input'] input").fill(description);
        page.locator("[data-test='transaction-create-" + submitButton + "']").click();
        confirmation.waitFor();
    }

    public void returnToTransactions() {
        confirmation.click();
        page.locator("[data-test='transaction-list']").waitFor();
    }
}
