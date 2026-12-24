package framework.ui.pages;

import com.microsoft.playwright.Page;
import framework.config.AppUrls;

public class NotificationsPage {

    private final Page page;

    public NotificationsPage(Page page) {
        this.page = page;
    }

    public NotificationsPage open() {
        page.navigate(AppUrls.app() + "/notifications");
        return this;
    }

    public void markAsRead(String notificationId) {
        page.locator("[data-test='notification-mark-read-" + notificationId + "']").click();
    }
}
