package framework.api.clients;

import framework.api.model.request.LoginRequest;
import framework.api.model.response.LoginResponse;
import framework.api.model.response.RawApiResponse;
import com.microsoft.playwright.APIResponse;
import com.google.gson.Gson;
import framework.apiConfigs.RestClient;

public class LoginApiClient {
    private static final String LOGIN_PATH = "/login";
    private static final String CHECK_AUTH_PATH = "/checkAuth";

    private final RestClient restClient;
    private final Gson gson;

    public LoginApiClient(RestClient restClient) {
        this.restClient = restClient;
        this.gson = new Gson();
    }

    public LoginResponse login(String username, String password) {
        return login(new LoginRequest(username, password));
    }

    public LoginResponse login(LoginRequest loginRequest) {
        APIResponse response = restClient.post(LOGIN_PATH, gson.toJson(loginRequest));
        try {
            if (response.status() < 200 || response.status() >= 300) {
                LoginResponse errorResponse = new LoginResponse();
                errorResponse.setStatusCode(response.status());
                errorResponse.setMessage(response.text());
                return errorResponse;
            }

            LoginResponse loginResponse = gson.fromJson(response.text(), LoginResponse.class);
            loginResponse.setConnectSidCookie(response.headers().get("set-cookie"));
            loginResponse.setStatusCode(response.status());
            return loginResponse;
        } finally {
            response.dispose();
        }
    }

    public RawApiResponse checkAuth() {
        APIResponse response = restClient.get(CHECK_AUTH_PATH);
        try {
            return new RawApiResponse(response.status(), response.text());
        } finally {
            response.dispose();
        }
    }
}
