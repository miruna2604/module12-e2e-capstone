package framework.ui.pages;

import com.microsoft.playwright.Page;
import framework.config.AppUrls;

public class BankAccountsPage {

    private final Page page;

    public BankAccountsPage(Page page) {
        this.page = page;
    }

    public BankAccountsPage open() {
        page.navigate(AppUrls.app() + "/bankaccounts");
        return this;
    }

    public void delete(String bankAccountId) {
        page.locator("[data-test='bankaccount-list-item-" + bankAccountId + "'] [data-test='bankaccount-delete']")
                .click();
    }
}
