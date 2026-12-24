package framework.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import framework.config.AppUrls;

public class TransactionDetailPage {

    private final Page page;
    private final String transactionId;

    public TransactionDetailPage(Page page, String transactionId) {
        this.page = page;
        this.transactionId = transactionId;
    }

    public TransactionDetailPage open() {
        page.navigate(AppUrls.app() + "/transaction/" + transactionId);
        return this;
    }

    public void like() {
        page.locator("[data-test='transaction-like-button-" + transactionId + "']").click();
    }

    public void comment(String text) {
        Locator commentInput = page.locator("[data-test='transaction-comment-input-" + transactionId + "']");
        commentInput.fill(text);
        commentInput.press("Enter");
    }

    public void acceptRequest() {
        page.locator("[data-test='transaction-accept-request-" + transactionId + "']").click();
    }

    public void rejectRequest() {
        page.locator("[data-test='transaction-reject-request-" + transactionId + "']").click();
    }

    public String recipient() {
        return page.locator("[data-test='transaction-receiver-" + transactionId + "']").innerText();
    }

    public String description() {
        return page.locator("[data-test='transaction-description']").innerText();
    }

    public String amount() {
        return page.locator("[data-test='transaction-amount-" + transactionId + "']").innerText();
    }

    public boolean hasComment(String text) {
        Locator comment = page.locator("[data-test^='comment-list-item-']")
                .filter(new Locator.FilterOptions().setHasText(text));
        comment.waitFor();
        return comment.isVisible();
    }
}
