package framework.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class MyAccountPage {

    private final Locator userSettingsText;

    public MyAccountPage(Page page) {
        userSettingsText = page.getByText("User Settings");
    }

    public boolean isMyAccountPageVisible() {
        return userSettingsText.isVisible();
    }
}
