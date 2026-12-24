package framework.api.clients;

import framework.api.model.response.NotificationsResponse;
import com.google.gson.Gson;
import com.microsoft.playwright.APIResponse;
import framework.apiConfigs.RestClient;

import java.util.Map;

public class NotificationApiClient {
    private static final String NOTIFICATIONS_PATH = "/notifications";

    private final RestClient restClient;
    private final Gson gson;

    public NotificationApiClient(RestClient restClient) {
        this.restClient = restClient;
        this.gson = new Gson();
    }

    public NotificationsResponse getNotifications() {
        APIResponse response = restClient.get(NOTIFICATIONS_PATH);
        try {
            return gson.fromJson(response.text(), NotificationsResponse.class);
        } finally {
            response.dispose();
        }
    }

    /** Marks a notification of the logged-in user as read and returns the HTTP status. */
    public int markAsRead(String notificationId) {
        APIResponse response = restClient.patch(
                NOTIFICATIONS_PATH + "/" + notificationId,
                gson.toJson(Map.of("isRead", true))
        );
        try {
            return response.status();
        } finally {
            response.dispose();
        }
    }
}
