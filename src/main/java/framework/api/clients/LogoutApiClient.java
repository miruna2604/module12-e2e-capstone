package framework.api.clients;

import framework.api.model.request.LogoutRequest;
import framework.api.model.response.RawApiResponse;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.microsoft.playwright.APIResponse;
import framework.apiConfigs.RestClient;

public class LogoutApiClient {
    private static final String LOGOUT_PATH = "/logout";

    private final RestClient restClient;
    private final Gson gson;

    public LogoutApiClient(RestClient restClient) {
        this.restClient = restClient;
        this.gson = new Gson();
    }

    public JsonElement logout() {
        return logout(new LogoutRequest());
    }

    public JsonElement logout(LogoutRequest request) {
        APIResponse response = restClient.post(LOGOUT_PATH);
        try {
            String responseBody = response.text();
            return responseBody == null || responseBody.isBlank()
                    ? null
                    : gson.fromJson(responseBody, JsonElement.class);
        } finally {
            response.dispose();
        }
    }

    public RawApiResponse logoutWithStatus() {
        APIResponse response = restClient.post(LOGOUT_PATH);
        try {
            return new RawApiResponse(response.status(), response.text());
        } finally {
            response.dispose();
        }
    }
}
