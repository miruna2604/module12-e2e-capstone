package ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class NewTransactionPage {

    private Page page;
    private Locator userListItems;
    private Locator amountInput;
    private Locator noteInput;
    private Locator payButton;

    private Locator userSearchInput;
    private Locator returnToTransactionsButton;
    private Locator transactionCompleteMessage;
    private Locator createAnotherTransactionButton;

    public void init(Page page) {
        this.page = page;
        userListItems = page.locator("[data-test^='user-list-item-']");
        amountInput = page.locator("#amount");
        noteInput = page.locator("#transaction-create-description-input");
        payButton = page.locator("[data-test='transaction-create-submit-payment']");
        userSearchInput = page.locator("[data-test='user-list-search-input']");
        returnToTransactionsButton = page.locator("[data-test='new-transaction-return-to-transactions']");
        transactionCompleteMessage = page.getByText("Complete", new Page.GetByTextOptions().setExact(true));
        createAnotherTransactionButton = page.locator("[data-test='new-transaction-create-another-transaction']");
    }

    public void createTransaction(String recipient, String amount, String description) {
        selectUser(recipient);
        pay(amount, description);
    }

    public void selectUser(String recipient) {
        userSearchInput.fill(recipient);
        userListItems
                .filter(new Locator.FilterOptions().setHasText(recipient))
                .click();
        amountInput.waitFor();
    }

    public void pay(String amount, String note) {
        amountInput.fill(amount);
        noteInput.fill(note);
        payButton.click();
        transactionCompleteMessage.waitFor();
    }

    public boolean isReturnToTransactionsVisible() {
        return returnToTransactionsButton.isVisible();
    }

    public boolean isTransactionCompleteVisible() {
        return transactionCompleteMessage.isVisible();
    }

    public boolean isCreateAnotherTransactionVisible() {
        return createAnotherTransactionButton.isVisible();
    }
}