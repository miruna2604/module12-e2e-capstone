package framework.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class HomePage {

    private final Page page;
    private final Locator logoutButton;
    private final Locator transactionList;
    private final Locator myAccountLink;

    public HomePage(Page page) {
        this.page = page;
        logoutButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Logout"));
        transactionList = page.locator("[data-test='transaction-list']");
        myAccountLink = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("My Account"));
    }

    public void waitUntilLoaded() {
        transactionList.waitFor();
    }

    public boolean isHomePageVisible() {
        return transactionList.isVisible();
    }

    public boolean isLogoutButtonVisible() {
        return logoutButton.isVisible();
    }

    public void navigateToMine() {
        page.locator("[data-test='nav-personal-tab']").click();
    }

    public TransactionDetailPage openTransaction(String description) {
        String prefix = "transaction-item-";
        Locator item = page.locator("[data-test^='transaction-item-']")
                .filter(new Locator.FilterOptions().setHasText(description));
        item.waitFor();

        String testId = item.getAttribute("data-test");
        if (testId == null || !testId.startsWith(prefix)) {
            throw new IllegalStateException("Could not identify transaction item for: " + description);
        }

        String transactionId = testId.substring(prefix.length());
        item.click();
        return new TransactionDetailPage(page, transactionId);
    }

    public MyAccountPage navigateToMyAccount() {
        myAccountLink.click();
        return new MyAccountPage(page);
    }
}
